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

class EvaluationSchemaDescriptionOverlayTest {

    @Test
    void appliesDescriptionsWithoutChangingPhysicalFactsOrExamples() {
        EvaluationExecutionContext context = context();
        Mschema physical = physicalSchema();
        BirdSchemaDescription descriptions = descriptions("sample_db");

        Mschema merged =
                EvaluationSchemaDescriptionOverlay.apply(context, physical, descriptions);

        Mschema.TableDef drivers = merged.tables().get("p_drivers");
        assertEquals("physical table comment", drivers.comment());
        assertEquals("INT", drivers.fields().get("driver_id").type());
        assertTrue(drivers.fields().get("driver_id").primaryKey());
        assertEquals("official driver identifier",
                drivers.fields().get("driver_id").comment());
        assertEquals(List.of("physical-example"),
                drivers.fields().get("driver_id").examples());
        assertEquals("official driver name", drivers.fields().get("name").comment());
        assertEquals(List.of(), drivers.fields().get("name").examples());
        assertEquals(physical.foreignKeys(), merged.foreignKeys());
    }

    @Test
    void rejectsDifferentDbId() {
        EvaluationExecutionContext context = context();
        BirdSchemaDescription description = descriptions("other_db");
        Mschema physical = physicalSchema();
        Mschema wrongPhysicalDb = new Mschema(
                "other_db", physical.tables(), physical.foreignKeys());

        IllegalStateException error = assertThrows(
                IllegalStateException.class,
                () -> EvaluationSchemaDescriptionOverlay.apply(
                        context, physical, description));
        assertThrows(
                IllegalStateException.class,
                () -> EvaluationSchemaDescriptionOverlay.apply(
                        context, wrongPhysicalDb, descriptions("sample_db")));

        assertTrue(error.getMessage().contains("db_id"));
    }

    @Test
    void rejectsTableAndColumnSetMismatch() {
        EvaluationExecutionContext context = context();
        BirdSchemaDescription missingTable = new BirdSchemaDescription(
                "sample_db",
                Map.of("p_drivers", descriptions("sample_db").tables().get("p_drivers")));
        BirdSchemaDescription missingColumn = new BirdSchemaDescription(
                "sample_db",
                Map.of(
                        "p_drivers", new BirdSchemaDescription.Table(
                                "p_drivers",
                                Map.of("driver_id", new BirdSchemaDescription.Field(
                                        "int", "official driver identifier", "[1]")),
                                Set.of("driver_id"),
                                List.of()),
                        "p_results", descriptions("sample_db").tables().get("p_results")));

        assertThrows(IllegalStateException.class,
                () -> EvaluationSchemaDescriptionOverlay.apply(
                        context, physicalSchema(), missingTable));
        assertThrows(IllegalStateException.class,
                () -> EvaluationSchemaDescriptionOverlay.apply(
                        context, physicalSchema(), missingColumn));
    }

    @Test
    void rejectsPrimaryKeyAndForeignKeyMismatch() {
        EvaluationExecutionContext context = context();
        BirdSchemaDescription.Table drivers = descriptions("sample_db").tables().get("p_drivers");
        BirdSchemaDescription.Table results = descriptions("sample_db").tables().get("p_results");
        BirdSchemaDescription badPrimaryKey = new BirdSchemaDescription(
                "sample_db",
                Map.of(
                        "p_drivers", new BirdSchemaDescription.Table(
                                "p_drivers", drivers.fields(), Set.of("name"), List.of()),
                        "p_results", results));
        BirdSchemaDescription badForeignKey = new BirdSchemaDescription(
                "sample_db",
                Map.of(
                        "p_drivers", drivers,
                        "p_results", new BirdSchemaDescription.Table(
                                "p_results", results.fields(), results.primaryKey(), List.of())));

        assertThrows(IllegalStateException.class,
                () -> EvaluationSchemaDescriptionOverlay.apply(
                        context, physicalSchema(), badPrimaryKey));
        assertThrows(IllegalStateException.class,
                () -> EvaluationSchemaDescriptionOverlay.apply(
                        context, physicalSchema(), badForeignKey));
    }

    @Test
    void rejectsConflictingNonBlankComments() {
        EvaluationExecutionContext context = context();
        Map<String, Mschema.FieldDef> driverFields = new LinkedHashMap<>();
        driverFields.put("driver_id", new Mschema.FieldDef(
                "INT", true, false, "conflicting physical comment", List.of()));
        driverFields.put("name", new Mschema.FieldDef(
                "VARCHAR", false, true, "", List.of()));
        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        tables.put("p_drivers", new Mschema.TableDef("", driverFields));
        tables.put("p_results", physicalSchema().tables().get("p_results"));
        Mschema conflictingPhysical = new Mschema(
                "sample_db", tables, physicalSchema().foreignKeys());

        IllegalStateException error = assertThrows(
                IllegalStateException.class,
                () -> EvaluationSchemaDescriptionOverlay.apply(
                        context, conflictingPhysical, descriptions("sample_db")));

        assertTrue(error.getMessage().contains("冲突"));
    }

    private static EvaluationExecutionContext context() {
        return EvaluationSchemaTestFixtures.mappedContext(
                "sample_db",
                new LinkedHashMap<>(Map.of(
                        "p_drivers", "drivers",
                        "p_results", "results")));
    }

    private static Mschema physicalSchema() {
        Map<String, Mschema.FieldDef> driverFields = new LinkedHashMap<>();
        driverFields.put("driver_id", new Mschema.FieldDef(
                "INT", true, false, "", List.of("physical-example")));
        driverFields.put("name", new Mschema.FieldDef(
                "VARCHAR", false, true, "", List.of()));
        Map<String, Mschema.FieldDef> resultFields = new LinkedHashMap<>();
        resultFields.put("result_id", new Mschema.FieldDef(
                "INT", true, false, "", List.of()));
        resultFields.put("driver_id", new Mschema.FieldDef(
                "INT", false, false, "", List.of()));

        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        tables.put("p_drivers", new Mschema.TableDef(
                "physical table comment", driverFields));
        tables.put("p_results", new Mschema.TableDef("", resultFields));
        return new Mschema(
                "sample_db",
                tables,
                List.of(new Mschema.FkDef(
                        "p_results", "driver_id", "p_drivers", "driver_id")));
    }

    private static BirdSchemaDescription descriptions(String dbId) {
        Map<String, BirdSchemaDescription.Field> driverFields = new LinkedHashMap<>();
        driverFields.put("driver_id", new BirdSchemaDescription.Field(
                "int", "official driver identifier", "[1, 2]"));
        driverFields.put("name", new BirdSchemaDescription.Field(
                "varchar(255)", "official driver name", "['Alice', 'Bob']"));

        Map<String, BirdSchemaDescription.Field> resultFields = new LinkedHashMap<>();
        resultFields.put("result_id", new BirdSchemaDescription.Field(
                "int", "official result identifier", "[10]"));
        resultFields.put("driver_id", new BirdSchemaDescription.Field(
                "int", "official result driver", "[1]"));

        Map<String, BirdSchemaDescription.Table> tables = new LinkedHashMap<>();
        tables.put("p_drivers", new BirdSchemaDescription.Table(
                "p_drivers", driverFields, Set.of("driver_id"), List.of()));
        tables.put("p_results", new BirdSchemaDescription.Table(
                "p_results",
                resultFields,
                Set.of("result_id"),
                List.of(new Mschema.FkDef(
                        "p_results", "driver_id", "p_drivers", "driver_id"))));
        return new BirdSchemaDescription(dbId, tables);
    }
}
