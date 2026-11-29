package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Static audit for the locked official student_club schema.
 *
 * <p>This test deliberately reads only the local official schema snapshot. It
 * does not connect to MySQL or claim that the image's physical metadata has
 * been verified.</p>
 */
class StudentClubOfficialSchemaAuditTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Path SCHEMA_PATH =
            Path.of("eval", "datasets", "bird", "schema", "mysql.json");
    private static final long LOCKED_SIZE = 76_862L;
    private static final String LOCKED_SHA256 =
            "5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce";
    private static final String DB_ID = "student_club";

    private static final List<String> EXPECTED_TABLES = List.of(
            "event",
            "major",
            "zip_code",
            "attendance",
            "budget",
            "expense",
            "income",
            "member");

    private static final Map<String, Integer> EXPECTED_COLUMN_COUNTS = Map.of(
            "event", 7,
            "major", 4,
            "zip_code", 6,
            "attendance", 2,
            "budget", 7,
            "expense", 7,
            "income", 6,
            "member", 9);

    private static final Map<String, Integer> EXPECTED_FOREIGN_KEY_COUNTS = Map.of(
            "event", 0,
            "major", 0,
            "zip_code", 0,
            "attendance", 2,
            "budget", 1,
            "expense", 2,
            "income", 1,
            "member", 2);

    @Test
    void lockedFileSelectsOnlyTheRequestedDbId() {
        BirdSchemaDescriptionCatalog catalog = lockedCatalog();

        BirdSchemaDescription studentClub = catalog.select(DB_ID);
        BirdSchemaDescription formulaOne = catalog.select("formula_1");

        assertEquals(LOCKED_SIZE, catalog.sourceSizeBytes());
        assertEquals(LOCKED_SHA256, catalog.sourceSha256());
        assertEquals(DB_ID, studentClub.dbId());
        assertEquals(EXPECTED_TABLES, List.copyOf(studentClub.tables().keySet()));
        assertTrue(Collections.disjoint(
                studentClub.tables().keySet(), formulaOne.tables().keySet()));
        assertSame(studentClub, catalog.select(DB_ID));
    }

    @Test
    void tableColumnsAndPrimaryKeysArePinned() {
        BirdSchemaDescription studentClub = lockedCatalog().select(DB_ID);

        assertEquals(8, studentClub.tables().size());
        assertEquals(EXPECTED_COLUMN_COUNTS, tableColumnCounts(studentClub));
        assertEquals(48, allFields(studentClub).size());
        assertEquals(
                Map.of(
                        "event", Set.of("event_id"),
                        "major", Set.of("major_id"),
                        "zip_code", Set.of("zip_code"),
                        "attendance", Set.of("link_to_event", "link_to_member"),
                        "budget", Set.of("budget_id"),
                        "expense", Set.of("expense_id"),
                        "income", Set.of("income_id"),
                        "member", Set.of("member_id")),
                primaryKeys(studentClub));
        assertEquals(8, studentClub.tables().values().stream()
                .filter(table -> !table.primaryKey().isEmpty())
                .count());
        assertEquals(9, studentClub.tables().values().stream()
                .mapToInt(table -> table.primaryKey().size())
                .sum());
    }

    @Test
    void foreignKeysTypesAndDescriptionsArePinned() {
        BirdSchemaDescription studentClub = lockedCatalog().select(DB_ID);

        assertEquals(EXPECTED_FOREIGN_KEY_COUNTS, foreignKeyCounts(studentClub));
        assertEquals(
                Set.of(
                        "attendance.link_to_event->event.event_id",
                        "attendance.link_to_member->member.member_id",
                        "budget.link_to_event->event.event_id",
                        "expense.link_to_member->member.member_id",
                        "expense.link_to_budget->budget.budget_id",
                        "income.link_to_member->member.member_id",
                        "member.zip->zip_code.zip_code",
                        "member.link_to_major->major.major_id"),
                foreignKeyEdges(studentClub));

        List<BirdSchemaDescription.Field> fields = allFields(studentClub);
        assertEquals(
                Map.of(
                        "double", 3L,
                        "int", 4L,
                        "text", 28L,
                        "varchar(256)", 13L),
                fields.stream().collect(Collectors.groupingBy(
                        BirdSchemaDescription.Field::type, Collectors.counting())));
        assertEquals(48, fields.stream()
                .filter(field -> !field.description().isBlank())
                .count());
        assertEquals(47, fields.stream()
                .filter(field -> !field.rawExamples().isBlank())
                .filter(field -> !"[]".equals(field.rawExamples()))
                .count());

        BirdSchemaDescription.Field incomeNotes =
                studentClub.table("income").fields().get("notes");
        assertTrue(incomeNotes.description().contains("free-text"));
        assertEquals("[]", incomeNotes.rawExamples());
    }

    @Test
    void officialSchemaTextContainsNoGoldAnswerOrDmlMarkers() throws IOException {
        String json = Files.readString(SCHEMA_PATH, StandardCharsets.UTF_8);
        Map<String, String> root = MAPPER.readValue(
                json, new TypeReference<LinkedHashMap<String, String>>() {
                });

        assertEquals(11, root.size());
        assertTrue(root.containsKey(DB_ID));
        String schemaText = root.get(DB_ID);
        assertEquals(6_652, schemaText.length());
        for (String keyword : List.of(
                "SELECT", "INSERT", "UPDATE", "DELETE",
                "DROP", "ALTER", "TRUNCATE", "GOLD", "ANSWER")) {
            assertFalse(
                    Pattern.compile("(?i)\\b" + keyword + "\\b")
                            .matcher(schemaText)
                            .find(),
                    "官方 Schema 中出现疑似 gold/答案/SQL 标记：" + keyword);
        }
    }

    private static BirdSchemaDescriptionCatalog lockedCatalog() {
        return BirdSchemaDescriptionCatalog.fromLockedFile(
                SCHEMA_PATH, LOCKED_SIZE, LOCKED_SHA256);
    }

    private static Map<String, Integer> tableColumnCounts(
            BirdSchemaDescription description) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        description.tables().forEach(
                (table, value) -> counts.put(table, value.fields().size()));
        return counts;
    }

    private static Map<String, Integer> foreignKeyCounts(
            BirdSchemaDescription description) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        description.tables().forEach(
                (table, value) -> counts.put(table, value.foreignKeys().size()));
        return counts;
    }

    private static Map<String, Set<String>> primaryKeys(
            BirdSchemaDescription description) {
        Map<String, Set<String>> keys = new LinkedHashMap<>();
        description.tables().forEach(
                (table, value) -> keys.put(table, Set.copyOf(value.primaryKey())));
        return keys;
    }

    private static Set<String> foreignKeyEdges(
            BirdSchemaDescription description) {
        return description.tables().values().stream()
                .flatMap(table -> table.foreignKeys().stream())
                .map(foreignKey -> foreignKey.table() + "." + foreignKey.column()
                        + "->" + foreignKey.refTable() + "." + foreignKey.refColumn())
                .collect(Collectors.toSet());
    }

    private static List<BirdSchemaDescription.Field> allFields(
            BirdSchemaDescription description) {
        return description.tables().values().stream()
                .flatMap(table -> table.fields().values().stream())
                .toList();
    }
}
