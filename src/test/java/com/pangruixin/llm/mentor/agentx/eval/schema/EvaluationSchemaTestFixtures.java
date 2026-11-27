package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationSchemaRef;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTarget;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTestFixtures;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

final class EvaluationSchemaTestFixtures {

    private EvaluationSchemaTestFixtures() {
    }

    static EvaluationExecutionContext formula1Context() {
        return EvaluationExecutionContext.of(EvaluationTestFixtures.formula1Target());
    }

    static EvaluationExecutionContext mappedContext(
            String dbId,
            Map<String, String> tableMappings) {
        EvaluationSchemaRef schema = new EvaluationSchemaRef(
                "bird-mini-dev",
                dbId,
                "synthetic-test-only",
                "mysql-8.4.0",
                tableMappings);
        EvaluationTarget target = new EvaluationTarget(
                "bird-mini-dev/" + dbId,
                dbId,
                "bird-mini-dev/synthetic",
                "jdbc:mysql://127.0.0.1:13307/" + dbId,
                "bird_ro",
                "unused-password",
                dbId,
                "127.0.0.1",
                13307,
                schema);
        return EvaluationExecutionContext.of(target);
    }

    static Mschema formula1Metadata() {
        EvaluationExecutionContext context = formula1Context();
        Map<String, Mschema.TableDef> tables = new TreeMap<>();
        context.target().schema().physicalTableNames().stream().sorted()
                .forEach(name -> tables.put(name, new Mschema.TableDef("", Map.of())));
        return new Mschema(context.dbId(), tables, List.of());
    }

    static Mschema.FieldDef field(
            String type,
            boolean primaryKey,
            boolean nullable,
            String comment,
            String... examples) {
        return new Mschema.FieldDef(
                type, primaryKey, nullable, comment, List.of(examples));
    }

    static Mschema.TableDef table(
            String comment,
            Map<String, Mschema.FieldDef> fields) {
        return new Mschema.TableDef(comment, new LinkedHashMap<>(fields));
    }
}
