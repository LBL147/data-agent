package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTestFixtures;
import com.pangruixin.llm.mentor.agentx.service.MschemaIntrospector;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EvaluationSchemaSnapshotServiceTest {

    @Test
    void capturesCanonicalMetadataOnlySnapshot() {
        EvaluationExecutionContext context = EvaluationSchemaTestFixtures.mappedContext(
                "sample_db", Map.of(
                        "p_drivers", "drivers",
                        "p_results", "results"));
        HikariDataSource dataSource = mock(HikariDataSource.class);
        EvaluationDataSourceManager manager = EvaluationTestFixtures.manager(
                EvaluationTestFixtures.registry(context.target()),
                ignored -> dataSource);
        MschemaIntrospector introspector = mock(MschemaIntrospector.class);
        when(introspector.readSchema(
                same(dataSource),
                eq(context.dbId()),
                isNull(),
                eq(List.of()),
                eq(false)))
                .thenReturn(physicalSchema());
        EvaluationSchemaService service = new EvaluationSchemaService(manager, introspector);

        EvaluationSchemaSnapshot snapshot = service.snapshotMetadata(context);

        assertEquals(List.of("drivers", "results"),
                List.copyOf(snapshot.schema().tables().keySet()));
        assertEquals(EvaluationSchemaSnapshot.METADATA_ONLY_V1,
                snapshot.artifactPolicy());
        assertEquals(EvaluationSchemaHasher.hash(snapshot.schema()),
                snapshot.schemaHash());
    }

    private static Mschema physicalSchema() {
        Map<String, Mschema.FieldDef> driverFields = new LinkedHashMap<>();
        driverFields.put("driver_id",
                EvaluationSchemaTestFixtures.field("INT", true, false, ""));
        Map<String, Mschema.FieldDef> resultFields = new LinkedHashMap<>();
        resultFields.put("result_id",
                EvaluationSchemaTestFixtures.field("INT", true, false, ""));
        resultFields.put("driver_id",
                EvaluationSchemaTestFixtures.field("INT", true, false, ""));

        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        tables.put("p_drivers",
                EvaluationSchemaTestFixtures.table("", driverFields));
        tables.put("p_results",
                EvaluationSchemaTestFixtures.table("", resultFields));
        return new Mschema(
                "sample_db",
                tables,
                List.of(new Mschema.FkDef(
                        "p_results", "driver_id", "p_drivers", "driver_id")));
    }
}
