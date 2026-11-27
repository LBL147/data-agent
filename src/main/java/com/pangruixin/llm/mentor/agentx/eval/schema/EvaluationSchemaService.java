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
 * <p>Sample values are deliberately disabled in this step. The service rejects
 * a database or table set that differs from the target registry instead of
 * returning a partially matching schema.</p>
 */
public final class EvaluationSchemaService {

    private final EvaluationDataSourceManager dataSources;
    private final MschemaIntrospector introspector;

    public EvaluationSchemaService(
            EvaluationDataSourceManager dataSources,
            MschemaIntrospector introspector) {
        this.dataSources = Objects.requireNonNull(dataSources, "dataSources 不能为空");
        this.introspector = Objects.requireNonNull(introspector, "introspector 不能为空");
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
}
