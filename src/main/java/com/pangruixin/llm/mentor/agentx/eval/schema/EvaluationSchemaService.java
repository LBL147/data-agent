package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.service.MschemaIntrospector;

import javax.sql.DataSource;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Reads and validates metadata for exactly one registered benchmark target.
 *
 * <p>Sample values are only collected through the explicit target-sample
 * method and its bounded policy. The service rejects a database or table set
 * that differs from the target registry instead of returning a partially
 * matching schema.</p>
 */
public final class EvaluationSchemaService {

    private final EvaluationDataSourceManager dataSources;
    private final MschemaIntrospector introspector;
    private final EvaluationColumnTypeEnricher columnTypeEnricher;

    public EvaluationSchemaService(
            EvaluationDataSourceManager dataSources,
            MschemaIntrospector introspector) {
        this(dataSources, introspector, new EvaluationColumnTypeEnricher());
    }

    EvaluationSchemaService(
            EvaluationDataSourceManager dataSources,
            MschemaIntrospector introspector,
            EvaluationColumnTypeEnricher columnTypeEnricher) {
        this.dataSources = Objects.requireNonNull(dataSources, "dataSources 不能为空");
        this.introspector = Objects.requireNonNull(introspector, "introspector 不能为空");
        this.columnTypeEnricher = Objects.requireNonNull(
                columnTypeEnricher, "columnTypeEnricher 不能为空");
    }

    public Mschema introspectMetadata(EvaluationExecutionContext context) {
        Objects.requireNonNull(context, "context 不能为空");
        DataSource target = dataSources.acquire(context);
        String expectedDb = context.dbId();

        Mschema schema = introspector.readSchema(
                target, expectedDb, null, List.of(), false);
        if (!expectedDb.equals(schema.dbId())) {
            throw new IllegalStateException(
                    "目标 Schema 数据库不一致：expected=" + expectedDb
                            + ", actual=" + schema.dbId());
        }

        Set<String> expectedTables =
                new LinkedHashSet<>(context.target().schema().physicalTableNames());
        Set<String> actualTables = new LinkedHashSet<>(schema.tables().keySet());
        if (!expectedTables.equals(actualTables)) {
            Set<String> missing = new LinkedHashSet<>(expectedTables);
            missing.removeAll(actualTables);
            Set<String> unexpected = new LinkedHashSet<>(actualTables);
            unexpected.removeAll(expectedTables);
            throw new IllegalStateException(
                    "目标 Schema 表集合不一致：missing=" + missing
                            + ", unexpected=" + unexpected);
        }
        return schema;
    }

    /**
     * Captures a canonical, hash-addressed snapshot without sample values.
     */
    public EvaluationSchemaSnapshot snapshotMetadata(EvaluationExecutionContext context) {
        return snapshotMetadata(context, EvaluationSchemaSnapshot.METADATA_ONLY_V1);
    }

    public EvaluationSchemaSnapshot snapshotMetadata(
            EvaluationExecutionContext context,
            String artifactPolicy) {
        Objects.requireNonNull(context, "context 不能为空");
        Mschema canonical = canonicalSchema(context);
        return EvaluationSchemaSnapshot.of(context, canonical, artifactPolicy);
    }

    /**
     * Adds official field descriptions to a canonical metadata snapshot.
     *
     * <p>The catalog is an explicit trusted dependency. Descriptions are
     * selected by the context's db_id and only alter prompt-visible comments;
     * official types and raw examples are not imported.</p>
     */
    public EvaluationSchemaSnapshot snapshotMetadataWithOfficialDescriptions(
            EvaluationExecutionContext context,
            BirdSchemaDescriptionCatalog descriptions) {
        Objects.requireNonNull(context, "context 不能为空");
        Objects.requireNonNull(descriptions, "descriptions 不能为空");

        Mschema canonical = canonicalSchema(context);
        BirdSchemaDescription official = descriptions.select(context.dbId());
        Mschema described = EvaluationSchemaDescriptionOverlay.apply(
                context, canonical, official);
        return EvaluationSchemaSnapshot.of(
                context,
                described,
                EvaluationSchemaSnapshot.METADATA_PLUS_OFFICIAL_DESCRIPTIONS_V1);
    }

    public EvaluationSchemaSnapshot snapshotMetadataWithOfficialDescriptionsAndTargetSamples(
            EvaluationExecutionContext context,
            BirdSchemaDescriptionCatalog descriptions,
            EvaluationSamplePolicy samplePolicy,
            EvaluationSchemaSampleCollector sampleCollector) {
        Objects.requireNonNull(context, "context 不能为空");
        Objects.requireNonNull(descriptions, "descriptions 不能为空");
        Objects.requireNonNull(samplePolicy, "samplePolicy 不能为空");
        Objects.requireNonNull(sampleCollector, "sampleCollector 不能为空");

        Mschema physical = introspectMetadata(context);
        Mschema sampledPhysical = sampleCollector.collect(
                dataSources.acquire(context), physical, samplePolicy);
        Mschema canonical = EvaluationSchemaMapper.toCanonical(context, sampledPhysical);
        BirdSchemaDescription official = descriptions.select(context.dbId());
        Mschema described = EvaluationSchemaDescriptionOverlay.apply(
                context, canonical, official);
        return EvaluationSchemaSnapshot.of(
                context,
                described,
                EvaluationSchemaSnapshot
                        .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1);
    }

    /**
     * Builds the exact-type snapshot used by the BIRD artifact export.
     *
     * <p>The normal JDBC introspection stores base types such as
     * {@code VARCHAR}. Artifact export additionally reads MySQL
     * {@code COLUMN_TYPE} so the snapshot records values such as
     * {@code varchar(256)} that can be compared with the locked BIRD Schema.
     * Sampling still runs before type replacement so text-column selection
     * keeps its existing behavior.</p>
     */
    public EvaluationSchemaSnapshot snapshotForArtifactExport(
            EvaluationExecutionContext context,
            BirdSchemaDescriptionCatalog descriptions,
            EvaluationSamplePolicy samplePolicy,
            EvaluationSchemaSampleCollector sampleCollector) {
        Objects.requireNonNull(context, "context 不能为空");
        Objects.requireNonNull(descriptions, "descriptions 不能为空");
        Objects.requireNonNull(samplePolicy, "samplePolicy 不能为空");
        Objects.requireNonNull(sampleCollector, "sampleCollector 不能为空");

        Mschema physical = introspectMetadata(context);
        Mschema sampled = sampleCollector.collect(
                dataSources.acquire(context), physical, samplePolicy);
        Mschema exactTyped = columnTypeEnricher.enrich(
                dataSources.acquire(context), sampled);
        Mschema canonical = EvaluationSchemaMapper.toCanonical(
                context, exactTyped);
        BirdSchemaDescription official = descriptions.select(context.dbId());
        Mschema described = EvaluationSchemaDescriptionOverlay.apply(
                context, canonical, official);
        return EvaluationSchemaSnapshot.of(
                context,
                described,
                EvaluationSchemaSnapshot
                        .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1);
    }

    private Mschema canonicalSchema(EvaluationExecutionContext context) {
        Mschema physical = introspectMetadata(context);
        return EvaluationSchemaMapper.toCanonical(context, physical);
    }
}
