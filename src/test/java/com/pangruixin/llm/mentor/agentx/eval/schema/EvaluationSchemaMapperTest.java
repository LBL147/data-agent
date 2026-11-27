package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluationSchemaMapperTest {

    @Test
    void mapsPhysicalTablesAndForeignKeysToCanonicalNames() {
        EvaluationExecutionContext context = context();
        Mschema physical = physicalSchema();

        Mschema canonical = EvaluationSchemaMapper.toCanonical(context, physical);

        assertEquals(Set.of("drivers", "results"), canonical.tables().keySet());
        assertEquals(List.of("drivers", "results"),
                List.copyOf(canonical.tables().keySet()));
        assertEquals(List.of("driver_id", "name"),
                List.copyOf(canonical.tables().get("drivers").fields().keySet()));
        Mschema.FkDef fk = canonical.foreignKeys().get(0);
        assertEquals("results", fk.table());
        assertEquals("drivers", fk.refTable());
    }

    @Test
    void rejectsMissingOrExtraPhysicalTable() {
        EvaluationExecutionContext context = context();
        Map<String, Mschema.TableDef> missing = new LinkedHashMap<>(physicalSchema().tables());
        missing.remove("p_drivers");
        Map<String, Mschema.TableDef> extra = new LinkedHashMap<>(physicalSchema().tables());
        extra.put("p_extra", new Mschema.TableDef("", Map.of()));

        assertThrows(IllegalStateException.class,
                () -> EvaluationSchemaMapper.toCanonical(
                        context, new Mschema("sample_db", missing, List.of())));
        assertThrows(IllegalStateException.class,
                () -> EvaluationSchemaMapper.toCanonical(
                        context, new Mschema("sample_db", extra, List.of())));
    }

    @Test
    void rejectsForeignKeyToUnregisteredPhysicalTable() {
        EvaluationExecutionContext context = context();
        Mschema physical = new Mschema(
                "sample_db",
                physicalSchema().tables(),
                List.of(new Mschema.FkDef(
                        "p_results", "driver_id", "p_unknown", "driver_id")));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> EvaluationSchemaMapper.toCanonical(context, physical));
        assertTrue(error.getMessage().contains("未注册"));
    }

    private static EvaluationExecutionContext context() {
        Map<String, String> mapping = new LinkedHashMap<>();
        mapping.put("p_drivers", "drivers");
        mapping.put("p_results", "results");
        return EvaluationSchemaTestFixtures.mappedContext("sample_db", mapping);
    }

    private static Mschema physicalSchema() {
        Map<String, Mschema.FieldDef> driverFields = new LinkedHashMap<>();
        driverFields.put("driver_id",
                EvaluationSchemaTestFixtures.field("INT", true, false, ""));
        driverFields.put("name",
                EvaluationSchemaTestFixtures.field("VARCHAR", false, true, "name"));
        Map<String, Mschema.FieldDef> resultFields = new LinkedHashMap<>();
        resultFields.put("result_id",
                EvaluationSchemaTestFixtures.field("INT", true, false, ""));
        resultFields.put("driver_id",
                EvaluationSchemaTestFixtures.field("INT", true, false, ""));

        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        tables.put("p_results", EvaluationSchemaTestFixtures.table("", resultFields));
        tables.put("p_drivers", EvaluationSchemaTestFixtures.table("", driverFields));
        return new Mschema(
                "sample_db",
                tables,
                List.of(new Mschema.FkDef(
                        "p_results", "driver_id", "p_drivers", "driver_id")));
    }
}
