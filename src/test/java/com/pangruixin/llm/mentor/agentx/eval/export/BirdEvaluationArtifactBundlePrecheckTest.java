package com.pangruixin.llm.mentor.agentx.eval.export;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.export.BirdEvaluationArtifactBundleExporter.TargetExpectation;
import com.pangruixin.llm.mentor.agentx.eval.schema.BirdSchemaDescription;
import com.pangruixin.llm.mentor.agentx.eval.schema.BirdSchemaDescriptionCatalog;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTarget;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTestFixtures;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BirdEvaluationArtifactBundlePrecheckTest {

    private static final Path SCHEMA_PATH =
            Path.of("eval", "datasets", "bird", "schema", "mysql.json");
    private static final long SCHEMA_SIZE = 76_862L;
    private static final String SCHEMA_SHA256 =
            "5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce";
    private static final Path SUBSET_PATH =
            Path.of("eval", "datasets", "bird", "subset-20.jsonl");
    private static final long SUBSET_SIZE = 13_979L;
    private static final String SUBSET_SHA256 =
            "d696a8a5aca1502c9c3b99254800ac6812ea7d9a92c2219a231772d50c810a12";
    private static final String POLICY =
            EvaluationSchemaSnapshot
                    .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1;

    private final BirdEvaluationArtifactBundlePrecheck precheck =
            new BirdEvaluationArtifactBundlePrecheck();

    @Test
    void acceptsLockedOfficialSchemasAndReportsSafeCounts() {
        Fixture fixture = fixture();

        BirdEvaluationArtifactBundlePrecheck.PrecheckResult result =
                precheck.check(
                        fixture.snapshots(),
                        fixture.catalog(),
                        fixture.subset(),
                        fixture.expectations());

        assertTrue(result.ok(), () -> result.mismatches().toString());
        assertEquals(
                BirdEvaluationArtifactBundlePrecheck.CONTRACT_VERSION,
                result.contractVersion());
        assertEquals(SUBSET_SIZE, result.subsetSizeBytes());
        assertEquals(SUBSET_SHA256, result.subsetSha256());
        assertEquals(20, result.subsetRowCount());
        assertEquals(
                Map.of("formula_1", 10, "student_club", 10),
                result.subsetCountsByDb());
        assertEquals(2, result.targets().size());

        BirdEvaluationArtifactBundlePrecheck.TargetCheck formula =
                target(result, "formula_1");
        assertEquals(13, formula.tableCount());
        assertEquals(94, formula.columnCount());
        assertEquals(19, formula.foreignKeyCount());
        assertEquals(93, formula.describedFieldCount());
        assertEquals(13, formula.officialTableCount());
        assertEquals(94, formula.officialColumnCount());
        assertEquals(19, formula.officialForeignKeyCount());
        assertEquals(93, formula.officialDescribedFieldCount());

        BirdEvaluationArtifactBundlePrecheck.TargetCheck studentClub =
                target(result, "student_club");
        assertEquals(8, studentClub.tableCount());
        assertEquals(48, studentClub.columnCount());
        assertEquals(8, studentClub.foreignKeyCount());
        assertEquals(48, studentClub.describedFieldCount());
        assertEquals(8, studentClub.officialTableCount());
        assertEquals(48, studentClub.officialColumnCount());
        assertEquals(8, studentClub.officialForeignKeyCount());
        assertEquals(48, studentClub.officialDescribedFieldCount());

        String safeResult = result.toString();
        assertFalse(safeResult.contains("jdbc:"));
        assertFalse(safeResult.contains("bird_ro"));
        assertFalse(safeResult.contains("13307"));
        assertFalse(safeResult.contains("13308"));
        assertFalse(safeResult.contains("password"));
    }

    @Test
    void rejectsColumnTypeMismatch() {
        Fixture fixture = fixture();
        BirdSchemaDescription.Table table = fixture.formulaOfficial().tables()
                .entrySet().iterator().next().getValue();
        String tableName = table.name();
        String fieldName = table.fields().keySet().iterator().next();
        EvaluationSchemaSnapshot bad = replaceField(
                fixture.formulaSnapshot(),
                tableName,
                fieldName,
                field -> new Mschema.FieldDef(
                        "__wrong_type",
                        field.primaryKey(),
                        field.nullable(),
                        field.comment(),
                        field.examples()));

        BirdEvaluationArtifactBundlePrecheck.PrecheckResult result =
                precheck.check(
                        List.of(bad, fixture.studentSnapshot()),
                        fixture.catalog(),
                        fixture.subset(),
                        fixture.expectations());

        assertFalse(result.ok());
        assertTrue(result.mismatches().stream()
                .anyMatch(message -> message.contains("字段类型与官方 Schema 不一致")));
    }

    @Test
    void rejectsPrimaryKeyAndForeignKeyMismatches() {
        Fixture fixture = fixture();
        BirdSchemaDescription.Table table = fixture.formulaOfficial().tables()
                .values().stream()
                .filter(item -> !item.primaryKey().isEmpty())
                .findFirst()
                .orElseThrow();
        String pkField = table.primaryKey().iterator().next();
        EvaluationSchemaSnapshot badPrimaryKey = replaceField(
                fixture.formulaSnapshot(),
                table.name(),
                pkField,
                field -> new Mschema.FieldDef(
                        field.type(),
                        false,
                        field.nullable(),
                        field.comment(),
                        field.examples()));

        BirdEvaluationArtifactBundlePrecheck.PrecheckResult pkResult =
                precheck.check(
                        List.of(badPrimaryKey, fixture.studentSnapshot()),
                        fixture.catalog(),
                        fixture.subset(),
                        fixture.expectations());
        assertFalse(pkResult.ok());
        assertTrue(pkResult.mismatches().stream()
                .anyMatch(message -> message.contains("主键与官方 Schema 不一致")));

        List<Mschema.FkDef> foreignKeys = new ArrayList<>(
                fixture.formulaSnapshot().schema().foreignKeys());
        foreignKeys.remove(0);
        Mschema withoutForeignKey = new Mschema(
                fixture.formulaSnapshot().schema().dbId(),
                fixture.formulaSnapshot().schema().tables(),
                foreignKeys);
        EvaluationSchemaSnapshot badForeignKey = EvaluationSchemaSnapshot.of(
                fixture.formulaSnapshot().context(),
                withoutForeignKey,
                POLICY);

        BirdEvaluationArtifactBundlePrecheck.PrecheckResult fkResult =
                precheck.check(
                        List.of(badForeignKey, fixture.studentSnapshot()),
                        fixture.catalog(),
                        fixture.subset(),
                        fixture.expectations());
        assertFalse(fkResult.ok());
        assertTrue(fkResult.mismatches().stream()
                .anyMatch(message -> message.contains("外键集合与官方 Schema 不一致")));
    }

    @Test
    void rejectsDescriptionAndSampleBudgetMismatches() {
        Fixture fixture = fixture();
        BirdSchemaDescription.Table table = fixture.formulaOfficial().tables()
                .values().stream()
                .filter(item -> item.fields().values().stream()
                        .anyMatch(field -> !field.description().isBlank()))
                .findFirst()
                .orElseThrow();
        String fieldName = table.fields().entrySet().stream()
                .filter(entry -> !entry.getValue().description().isBlank())
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow();

        EvaluationSchemaSnapshot badDescription = replaceField(
                fixture.formulaSnapshot(),
                table.name(),
                fieldName,
                field -> new Mschema.FieldDef(
                        field.type(),
                        field.primaryKey(),
                        field.nullable(),
                        "not the official description",
                        field.examples()));
        BirdEvaluationArtifactBundlePrecheck.PrecheckResult descriptionResult =
                precheck.check(
                        List.of(badDescription, fixture.studentSnapshot()),
                        fixture.catalog(),
                        fixture.subset(),
                        fixture.expectations());
        assertFalse(descriptionResult.ok());
        assertTrue(descriptionResult.mismatches().stream()
                .anyMatch(message -> message.contains("字段描述与官方 Schema 不一致")));

        EvaluationSchemaSnapshot badSamples = replaceField(
                fixture.formulaSnapshot(),
                table.name(),
                fieldName,
                field -> new Mschema.FieldDef(
                        field.type(),
                        field.primaryKey(),
                        field.nullable(),
                        field.comment(),
                        List.of("a", "b", "c", "d")));
        BirdEvaluationArtifactBundlePrecheck.PrecheckResult sampleResult =
                precheck.check(
                        List.of(badSamples, fixture.studentSnapshot()),
                        fixture.catalog(),
                        fixture.subset(),
                        fixture.expectations());
        assertFalse(sampleResult.ok());
        assertTrue(sampleResult.mismatches().stream()
                .anyMatch(message -> message.contains("样例值超过每列预算")));
    }

    @Test
    void rejectsExpectationThatDoesNotMatchOfficialSchema() {
        Fixture fixture = fixture();
        TargetExpectation formula = fixture.expectations().get(0);
        TargetExpectation wrong = new TargetExpectation(
                formula.targetId(),
                formula.dbId(),
                formula.artifactPolicy(),
                formula.tableCount() + 1,
                formula.columnCount(),
                formula.foreignKeyCount(),
                formula.describedFieldCount());

        BirdEvaluationArtifactBundlePrecheck.PrecheckResult result =
                precheck.check(
                        fixture.snapshots(),
                        fixture.catalog(),
                        fixture.subset(),
                        List.of(wrong, fixture.expectations().get(1)));

        assertFalse(result.ok());
        assertTrue(result.mismatches().stream()
                .anyMatch(message -> message.contains("预期表数与官方 Schema 不一致")));
        assertTrue(result.mismatches().stream()
                .anyMatch(message -> message.contains("表数不符合目标预期")));
    }

    private static Fixture fixture() {
        BirdSchemaDescriptionCatalog catalog =
                BirdSchemaDescriptionCatalog.fromLockedFile(
                        SCHEMA_PATH, SCHEMA_SIZE, SCHEMA_SHA256);
        BirdSchemaDescription formulaOfficial = catalog.select("formula_1");
        BirdSchemaDescription studentOfficial = catalog.select("student_club");
        EvaluationTarget formulaTarget = EvaluationTestFixtures.formula1Target();
        EvaluationTarget studentTarget = EvaluationTestFixtures.studentClubTarget();
        EvaluationSchemaSnapshot formulaSnapshot =
                snapshot(formulaTarget, formulaOfficial);
        EvaluationSchemaSnapshot studentSnapshot =
                snapshot(studentTarget, studentOfficial);
        BirdEvaluationSubsetReader.LockedSubset subset =
                new BirdEvaluationSubsetReader().load(
                        SUBSET_PATH, SUBSET_SIZE, SUBSET_SHA256);
        return new Fixture(
                catalog,
                subset,
                formulaOfficial,
                formulaSnapshot,
                studentSnapshot,
                List.of(
                        expectation(formulaTarget, formulaOfficial),
                        expectation(studentTarget, studentOfficial)));
    }

    private static EvaluationSchemaSnapshot snapshot(
            EvaluationTarget target,
            BirdSchemaDescription official) {
        Map<String, Mschema.TableDef> tables = new TreeMap<>();
        for (Map.Entry<String, BirdSchemaDescription.Table> tableEntry
                : official.tables().entrySet()) {
            BirdSchemaDescription.Table table = tableEntry.getValue();
            Map<String, Mschema.FieldDef> fields = new TreeMap<>();
            for (Map.Entry<String, BirdSchemaDescription.Field> fieldEntry
                    : table.fields().entrySet()) {
                String fieldName = fieldEntry.getKey();
                BirdSchemaDescription.Field field = fieldEntry.getValue();
                fields.put(fieldName, new Mschema.FieldDef(
                        field.type(),
                        table.primaryKey().contains(fieldName),
                        false,
                        field.description(),
                        List.of("sample")));
            }
            tables.put(tableEntry.getKey(), new Mschema.TableDef("", fields));
        }
        List<Mschema.FkDef> foreignKeys = official.tables().values().stream()
                .flatMap(table -> table.foreignKeys().stream())
                .toList();
        return EvaluationSchemaSnapshot.of(
                EvaluationExecutionContext.of(target),
                new Mschema(target.dbId(), tables, foreignKeys),
                POLICY);
    }

    private static TargetExpectation expectation(
            EvaluationTarget target,
            BirdSchemaDescription official) {
        int columns = official.tables().values().stream()
                .mapToInt(table -> table.fields().size())
                .sum();
        int foreignKeys = official.tables().values().stream()
                .mapToInt(table -> table.foreignKeys().size())
                .sum();
        int described = (int) official.tables().values().stream()
                .flatMap(table -> table.fields().values().stream())
                .filter(field -> !field.description().isBlank())
                .count();
        return new TargetExpectation(
                target.targetId(),
                target.dbId(),
                POLICY,
                official.tables().size(),
                columns,
                foreignKeys,
                described);
    }

    private static EvaluationSchemaSnapshot replaceField(
            EvaluationSchemaSnapshot snapshot,
            String tableName,
            String fieldName,
            java.util.function.UnaryOperator<Mschema.FieldDef> replacement) {
        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        for (Map.Entry<String, Mschema.TableDef> tableEntry
                : snapshot.schema().tables().entrySet()) {
            Map<String, Mschema.FieldDef> fields = new LinkedHashMap<>();
            for (Map.Entry<String, Mschema.FieldDef> fieldEntry
                    : tableEntry.getValue().fields().entrySet()) {
                Mschema.FieldDef field = fieldEntry.getValue();
                if (tableEntry.getKey().equals(tableName)
                        && fieldEntry.getKey().equals(fieldName)) {
                    field = replacement.apply(field);
                }
                fields.put(fieldEntry.getKey(), field);
            }
            tables.put(tableEntry.getKey(), new Mschema.TableDef(
                    tableEntry.getValue().comment(), fields));
        }
        return EvaluationSchemaSnapshot.of(
                snapshot.context(),
                new Mschema(
                        snapshot.schema().dbId(),
                        tables,
                        snapshot.schema().foreignKeys()),
                POLICY);
    }

    private static BirdEvaluationArtifactBundlePrecheck.TargetCheck target(
            BirdEvaluationArtifactBundlePrecheck.PrecheckResult result,
            String dbId) {
        return result.targets().stream()
                .filter(target -> target.dbId().equals(dbId))
                .findFirst()
                .orElseThrow();
    }

    private record Fixture(
            BirdSchemaDescriptionCatalog catalog,
            BirdEvaluationSubsetReader.LockedSubset subset,
            BirdSchemaDescription formulaOfficial,
            EvaluationSchemaSnapshot formulaSnapshot,
            EvaluationSchemaSnapshot studentSnapshot,
            List<TargetExpectation> expectations) {

        private List<EvaluationSchemaSnapshot> snapshots() {
            return List.of(formulaSnapshot, studentSnapshot);
        }
    }
}
