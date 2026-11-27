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

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EvaluationSchemaServiceTest {

    @Test
    void acceptsExactDatabaseAndTableMappingWithMetadataOnlyMode() {
        Fixture fixture = fixture();
        Mschema schema = schema(fixture.context, false, false);
        when(fixture.introspector.readSchema(
                same(fixture.dataSource),
                eq(fixture.context.dbId()),
                isNull(),
                eq(List.of()),
                eq(false)))
                .thenReturn(schema);

        Mschema actual = fixture.service.introspectMetadata(fixture.context);

        assertSame(schema, actual);
        verify(fixture.introspector).readSchema(
                same(fixture.dataSource),
                eq(fixture.context.dbId()),
                isNull(),
                eq(List.of()),
                eq(false));
    }

    @Test
    void rejectsMissingTable() {
        Fixture fixture = fixture();
        when(fixture.introspector.readSchema(
                same(fixture.dataSource),
                eq(fixture.context.dbId()),
                isNull(),
                eq(List.of()),
                eq(false)))
                .thenReturn(schema(fixture.context, true, false));

        assertThrows(IllegalStateException.class,
                () -> fixture.service.introspectMetadata(fixture.context));
    }

    @Test
    void rejectsUnexpectedTable() {
        Fixture fixture = fixture();
        when(fixture.introspector.readSchema(
                same(fixture.dataSource),
                eq(fixture.context.dbId()),
                isNull(),
                eq(List.of()),
                eq(false)))
                .thenReturn(schema(fixture.context, false, true));

        assertThrows(IllegalStateException.class,
                () -> fixture.service.introspectMetadata(fixture.context));
    }

    @Test
    void rejectsDifferentDatabase() {
        Fixture fixture = fixture();
        when(fixture.introspector.readSchema(
                same(fixture.dataSource),
                eq(fixture.context.dbId()),
                isNull(),
                eq(List.of()),
                eq(false)))
                .thenReturn(new Mschema(
                        "other_db",
                        schemaTables(fixture.context, false, false),
                        List.of()));

        assertThrows(IllegalStateException.class,
                () -> fixture.service.introspectMetadata(fixture.context));
    }

    private static Fixture fixture() {
        var target = EvaluationTestFixtures.formula1Target();
        var registry = EvaluationTestFixtures.registry(target);
        HikariDataSource dataSource = mock(HikariDataSource.class);
        EvaluationDataSourceManager manager = EvaluationTestFixtures.manager(
                registry,
                ignored -> dataSource);
        MschemaIntrospector introspector = mock(MschemaIntrospector.class);
        return new Fixture(
                EvaluationExecutionContext.of(target),
                dataSource,
                introspector,
                new EvaluationSchemaService(manager, introspector));
    }

    private static Mschema schema(
            EvaluationExecutionContext context,
            boolean removeFirst,
            boolean addExtra) {
        return new Mschema(
                context.dbId(),
                schemaTables(context, removeFirst, addExtra),
                List.of());
    }

    private static Map<String, Mschema.TableDef> schemaTables(
            EvaluationExecutionContext context,
            boolean removeFirst,
            boolean addExtra) {
        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        List<String> names =
                context.target().schema().physicalTableNames().stream().sorted().toList();
        for (int i = 0; i < names.size(); i++) {
            if (removeFirst && i == 0) {
                continue;
            }
            tables.put(names.get(i), new Mschema.TableDef("", Map.of()));
        }
        if (addExtra) {
            tables.put("__unexpected_table", new Mschema.TableDef("", Map.of()));
        }
        return tables;
    }

    private record Fixture(
            EvaluationExecutionContext context,
            HikariDataSource dataSource,
            MschemaIntrospector introspector,
            EvaluationSchemaService service) {
    }
}
