package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BirdSchemaDescriptionParserTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final BirdSchemaDescriptionParser PARSER =
            new BirdSchemaDescriptionParser();
    private static final Path SCHEMA_PATH =
            Path.of("eval", "datasets", "bird", "schema", "mysql.json");

    @Test
    void parsesLockedFormula1Schema() {
        BirdSchemaDescription description = PARSER.parse(SCHEMA_PATH, "formula_1");

        assertEquals("formula_1", description.dbId());
        assertEquals(13, description.tables().size());
        assertEquals(
                Set.of("circuits", "constructorResults", "constructorStandings",
                        "constructors", "driverStandings", "drivers", "lapTimes",
                        "pitStops", "qualifying", "races", "results", "seasons", "status"),
                description.tables().keySet());

        int columnCount = description.tables().values().stream()
                .mapToInt(table -> table.fields().size())
                .sum();
        long primaryKeyTableCount = description.tables().values().stream()
                .filter(table -> !table.primaryKey().isEmpty())
                .count();
        int primaryKeyColumnCount = description.tables().values().stream()
                .mapToInt(table -> table.primaryKey().size())
                .sum();
        int foreignKeyCount = description.tables().values().stream()
                .mapToInt(table -> table.foreignKeys().size())
                .sum();
        long describedFields = description.tables().values().stream()
                .flatMap(table -> table.fields().values().stream())
                .filter(field -> !field.description().isBlank())
                .count();
        long exampleFields = description.tables().values().stream()
                .flatMap(table -> table.fields().values().stream())
                .filter(field -> !field.rawExamples().isBlank())
                .count();

        assertEquals(94, columnCount);
        assertEquals(13, primaryKeyTableCount);
        assertEquals(17, primaryKeyColumnCount);
        assertEquals(19, foreignKeyCount);
        assertEquals(93, describedFields);
        assertEquals(94, exampleFields);

        BirdSchemaDescription.Field altitude =
                description.table("circuits").fields().get("alt");
        assertEquals("", altitude.description());
        assertEquals("[]", altitude.rawExamples());
        assertTrue(description.table("circuits").fields().get("circuitId")
                .description().contains("identification number"));
    }

    @Test
    void selectsOnlyRequestedDbId() {
        BirdSchemaDescription formulaOne = PARSER.parse(SCHEMA_PATH, "formula_1");
        BirdSchemaDescription studentClub = PARSER.parse(SCHEMA_PATH, "student_club");

        assertEquals("student_club", studentClub.dbId());
        assertFalse(studentClub.tables().containsKey("circuits"));
        assertEquals("formula_1", formulaOne.dbId());
    }

    @Test
    void rejectsUnknownDbId() {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> PARSER.parse(SCHEMA_PATH, "unknown_db"));

        assertTrue(error.getMessage().contains("不存在 db_id"));
    }

    @Test
    void rejectsDuplicateDbIdInJson() throws JsonProcessingException {
        String quotedSchema = MAPPER.writeValueAsString(validSchema());
        String json = "{\"formula_1\":" + quotedSchema
                + ",\"formula_1\":" + quotedSchema + "}";

        assertThrows(IllegalArgumentException.class,
                () -> PARSER.parse(json, "formula_1"));
    }

    @Test
    void rejectsDuplicateTableAndColumn() {
        String duplicateTable = validSchema() + "\n" + validSchema();
        String duplicateColumn = """
                CREATE TABLE `drivers` (
                    `driver_id` int, -- identifier; example: [1]
                    `driver_id` int, -- duplicate; example: [2]
                    PRIMARY KEY (`driver_id`)
                );
                """;

        assertThrows(IllegalArgumentException.class,
                () -> PARSER.parse(jsonFor("formula_1", duplicateTable), "formula_1"));
        assertThrows(IllegalArgumentException.class,
                () -> PARSER.parse(jsonFor("formula_1", duplicateColumn), "formula_1"));
    }

    @Test
    void rejectsUnsupportedStatementAndMalformedExample() {
        String unsupported = validSchema() + "\nINSERT INTO drivers VALUES (1);\n";
        String malformedExample = """
                CREATE TABLE `drivers` (
                    `driver_id` int, -- identifier; example: [1, 2
                    PRIMARY KEY (`driver_id`)
                );
                """;

        assertThrows(IllegalArgumentException.class,
                () -> PARSER.parse(jsonFor("formula_1", unsupported), "formula_1"));
        assertThrows(IllegalArgumentException.class,
                () -> PARSER.parse(jsonFor("formula_1", malformedExample), "formula_1"));
    }

    @Test
    void rejectsMissingPrimaryKeyAndUnknownForeignKey() {
        String missingPrimaryKey = """
                CREATE TABLE `drivers` (
                    `driver_id` int, -- identifier; example: [1]
                );
                """;
        String unknownForeignKey = """
                CREATE TABLE `results` (
                    `driver_id` int, -- identifier; example: [1]
                    PRIMARY KEY (`driver_id`),
                    FOREIGN KEY (`driver_id`) REFERENCES `missing` (`driver_id`)
                );
                """;

        assertThrows(IllegalArgumentException.class,
                () -> PARSER.parse(jsonFor("formula_1", missingPrimaryKey), "formula_1"));
        assertThrows(IllegalArgumentException.class,
                () -> PARSER.parse(jsonFor("formula_1", unknownForeignKey), "formula_1"));
    }

    private static String validSchema() {
        return """
                CREATE TABLE `drivers` (
                    `driver_id` int, -- unique driver identifier; example: [1, 2]
                    `name` varchar(255), -- driver name; example: ['Alice', 'Bob']
                    PRIMARY KEY (`driver_id`)
                );
                """;
    }

    private static String jsonFor(String dbId, String schema)
            throws JsonProcessingException {
        Map<String, String> root = new LinkedHashMap<>();
        root.put(dbId, schema);
        return MAPPER.writeValueAsString(root);
    }
}
