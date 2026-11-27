package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluationSchemaHasherTest {

    @Test
    void sameMetadataInDifferentOrderHasSameHash() {
        Mschema first = schema(
                false,
                "varchar",
                true,
                "driver name",
                List.of("Max", "Lewis"),
                "driver_id");
        Mschema second = schema(
                true,
                " VARCHAR ",
                true,
                " driver name ",
                List.of("Lewis", "Max"),
                "driver_id");

        assertEquals(EvaluationSchemaHasher.hash(first), EvaluationSchemaHasher.hash(second));
    }

    @Test
    void changedColumnSemanticsChangeHash() {
        Mschema baseline = schema(
                false, "VARCHAR", true, "driver name", List.of(), "driver_id");

        assertNotEquals(
                EvaluationSchemaHasher.hash(baseline),
                EvaluationSchemaHasher.hash(schema(
                        false, "CHAR", true, "driver name", List.of(), "driver_id")));
        assertNotEquals(
                EvaluationSchemaHasher.hash(baseline),
                EvaluationSchemaHasher.hash(schema(
                        false, "VARCHAR", false, "driver name", List.of(), "driver_id")));
        assertNotEquals(
                EvaluationSchemaHasher.hash(baseline),
                EvaluationSchemaHasher.hash(schema(
                        false, "VARCHAR", true, "full name", List.of(), "driver_id")));
    }

    @Test
    void changedForeignKeyOrDatabaseChangesHash() {
        Mschema baseline = schema(
                false, "VARCHAR", true, "", List.of(), "driver_id");
        Mschema changedFk = schema(
                false, "VARCHAR", true, "", List.of(), "constructor_id");
        Mschema changedDb = new Mschema(
                "other_db", baseline.tables(), baseline.foreignKeys());

        assertNotEquals(
                EvaluationSchemaHasher.hash(baseline),
                EvaluationSchemaHasher.hash(changedFk));
        assertNotEquals(
                EvaluationSchemaHasher.hash(baseline),
                EvaluationSchemaHasher.hash(changedDb));
    }

    @Test
    void hashIsLowercaseSha256() {
        String hash = EvaluationSchemaHasher.hash(schema(
                false, "VARCHAR", true, "", List.of(), "driver_id"));

        assertEquals(64, hash.length());
        assertTrue(hash.matches("[0-9a-f]{64}"));
    }

    private static Mschema schema(
            boolean reverse,
            String nameType,
            boolean nameNullable,
            String nameComment,
            List<String> examples,
            String resultForeignKeyColumn) {
        Map<String, Mschema.FieldDef> driverFields = new LinkedHashMap<>();
        Map<String, Mschema.FieldDef> resultFields = new LinkedHashMap<>();
        if (reverse) {
            driverFields.put("name", new Mschema.FieldDef(
                    nameType, false, nameNullable, nameComment, examples));
            driverFields.put("driver_id",
                    new Mschema.FieldDef("INT", true, false, "", List.of()));
            resultFields.put("driver_id",
                    new Mschema.FieldDef("INT", true, false, "", List.of()));
            resultFields.put("result_id",
                    new Mschema.FieldDef("INT", true, false, "", List.of()));
        } else {
            driverFields.put("driver_id",
                    new Mschema.FieldDef("INT", true, false, "", List.of()));
            driverFields.put("name", new Mschema.FieldDef(
                    nameType, false, nameNullable, nameComment, examples));
            resultFields.put("result_id",
                    new Mschema.FieldDef("INT", true, false, "", List.of()));
            resultFields.put("driver_id",
                    new Mschema.FieldDef("INT", true, false, "", List.of()));
        }

        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        if (reverse) {
            tables.put("results", new Mschema.TableDef("", resultFields));
            tables.put("drivers", new Mschema.TableDef("", driverFields));
        } else {
            tables.put("drivers", new Mschema.TableDef("", driverFields));
            tables.put("results", new Mschema.TableDef("", resultFields));
        }

        return new Mschema(
                "formula_1",
                tables,
                List.of(new Mschema.FkDef(
                        "results", "driver_id", "drivers", resultForeignKeyColumn)));
    }
}
