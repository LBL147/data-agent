package com.pangruixin.llm.mentor.agentx.eval.schema;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BirdSchemaDescriptionCatalogTest {

    private static final Path LOCKED_SCHEMA =
            Path.of("eval/datasets/bird/schema/mysql.json");
    private static final long LOCKED_SIZE = 76_862L;
    private static final String LOCKED_SHA256 =
            "5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce";

    @Test
    void loadsLockedFileAndCachesTheSelectedDbId() {
        BirdSchemaDescriptionCatalog catalog = lockedCatalog();

        BirdSchemaDescription first = catalog.select("formula_1");
        BirdSchemaDescription second = catalog.select("formula_1");

        assertEquals(LOCKED_SIZE, catalog.sourceSizeBytes());
        assertEquals(LOCKED_SHA256, catalog.sourceSha256());
        assertEquals("formula_1", first.dbId());
        assertEquals(13, first.tables().size());
        assertEquals(94, first.tables().values().stream()
                .mapToInt(table -> table.fields().size())
                .sum());
        assertEquals("full name of circuit",
                first.table("circuits").fields().get("name").description());
        assertEquals("", first.table("circuits").fields().get("alt").description());
        assertEquals("[]", first.table("circuits").fields().get("alt").rawExamples());
        assertSame(first, second);
    }

    @Test
    void selectsDifferentDbIdsWithoutSharingDescriptions() {
        BirdSchemaDescriptionCatalog catalog = lockedCatalog();

        BirdSchemaDescription formula1 = catalog.select("formula_1");
        BirdSchemaDescription studentClub = catalog.select("student_club");

        assertEquals("student_club", studentClub.dbId());
        assertNotEquals(formula1.tables().keySet(), studentClub.tables().keySet());
        assertTrue(studentClub.tables().size() > 0);
        assertSame(studentClub, catalog.select("student_club"));
    }

    @Test
    void rejectsWrongSizeOrHashBeforeParsing() {
        IllegalArgumentException sizeError = assertThrows(
                IllegalArgumentException.class,
                () -> BirdSchemaDescriptionCatalog.fromLockedFile(
                        LOCKED_SCHEMA, LOCKED_SIZE - 1, LOCKED_SHA256));
        IllegalArgumentException hashError = assertThrows(
                IllegalArgumentException.class,
                () -> BirdSchemaDescriptionCatalog.fromLockedFile(
                        LOCKED_SCHEMA,
                        LOCKED_SIZE,
                        "0000000000000000000000000000000000000000000000000000000000000000"));

        assertTrue(sizeError.getMessage().contains("大小"));
        assertTrue(hashError.getMessage().contains("SHA-256"));
    }

    @Test
    void rejectsUnknownAndBlankDbId() {
        BirdSchemaDescriptionCatalog catalog = lockedCatalog();

        IllegalArgumentException unknown = assertThrows(
                IllegalArgumentException.class,
                () -> catalog.select("not_in_schema"));

        assertTrue(unknown.getMessage().contains("not_in_schema"));
        assertThrows(IllegalArgumentException.class, () -> catalog.select(" "));
    }

    private static BirdSchemaDescriptionCatalog lockedCatalog() {
        return BirdSchemaDescriptionCatalog.fromLockedFile(
                LOCKED_SCHEMA, LOCKED_SIZE, LOCKED_SHA256);
    }
}
