package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema.FkDef;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Produces a deterministic SHA-256 hash for the prompt-visible schema.
 *
 * <p>Table, field, example and foreign-key ordering does not affect the result.
 * Type case and surrounding whitespace are normalized so metadata-driver noise
 * does not create a new cache identity.</p>
 */
public final class EvaluationSchemaHasher {

    private static final Comparator<FkDef> FOREIGN_KEY_ORDER =
            Comparator.comparing((FkDef fk) -> normalized(fk.table()))
                    .thenComparing(fk -> normalized(fk.column()))
                    .thenComparing(fk -> normalized(fk.refTable()))
                    .thenComparing(fk -> normalized(fk.refColumn()));

    private EvaluationSchemaHasher() {
    }

    public static String hash(Mschema schema) {
        Objects.requireNonNull(schema, "schema 不能为空");
        MessageDigest digest = sha256();

        writeToken(digest, schema.dbId());

        Map<String, Mschema.TableDef> tables = schema.tables();
        writeInt(digest, tables.size());
        tables.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> writeTable(digest, entry.getKey(), entry.getValue()));

        List<FkDef> foreignKeys = new ArrayList<>(schema.foreignKeys());
        foreignKeys.sort(FOREIGN_KEY_ORDER);
        writeInt(digest, foreignKeys.size());
        for (FkDef fk : foreignKeys) {
            writeToken(digest, fk.table());
            writeToken(digest, fk.column());
            writeToken(digest, fk.refTable());
            writeToken(digest, fk.refColumn());
        }

        return HexFormat.of().formatHex(digest.digest());
    }

    private static void writeTable(MessageDigest digest, String name, Mschema.TableDef table) {
        Objects.requireNonNull(table, "table 不能为空");
        writeToken(digest, name);
        writeToken(digest, table.comment());

        Map<String, Mschema.FieldDef> fields = table.fields();
        writeInt(digest, fields.size());
        fields.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> writeField(digest, entry.getKey(), entry.getValue()));
    }

    private static void writeField(MessageDigest digest, String name, Mschema.FieldDef field) {
        Objects.requireNonNull(field, "field 不能为空");
        writeToken(digest, name);
        writeToken(digest, normalized(field.type()).toUpperCase(Locale.ROOT));
        writeBoolean(digest, field.primaryKey());
        writeBoolean(digest, field.nullable());
        writeToken(digest, field.comment());

        List<String> examples = new ArrayList<>(field.examples());
        examples.replaceAll(EvaluationSchemaHasher::normalized);
        examples.sort(String::compareTo);
        writeInt(digest, examples.size());
        examples.forEach(example -> writeToken(digest, example));
    }

    private static void writeToken(MessageDigest digest, String value) {
        byte[] bytes = normalized(value).getBytes(StandardCharsets.UTF_8);
        digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(bytes.length).array());
        digest.update(bytes);
    }

    private static void writeInt(MessageDigest digest, int value) {
        digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(value).array());
    }

    private static void writeBoolean(MessageDigest digest, boolean value) {
        digest.update((byte) (value ? 1 : 0));
    }

    private static String normalized(String value) {
        return value == null ? "" : value.trim();
    }

    private static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("JVM 不支持 SHA-256", e);
        }
    }
}
