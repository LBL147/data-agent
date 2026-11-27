package com.pangruixin.llm.mentor.agentx.eval.schema;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Verified, target-selectable descriptions loaded from one locked BIRD Schema file.
 *
 * <p>The file bytes are read once and verified before any parsing. Parsed
 * descriptions are cached per db_id in this instance only; there is no global
 * source or cross-target fallback.</p>
 */
public final class BirdSchemaDescriptionCatalog {

    private static final Pattern SHA_256 = Pattern.compile("[0-9a-f]{64}");

    private final long sourceSizeBytes;
    private final String sourceSha256;
    private final String json;
    private final BirdSchemaDescriptionParser parser;
    private final ConcurrentHashMap<String, BirdSchemaDescription> descriptions;

    private BirdSchemaDescriptionCatalog(
            long sourceSizeBytes,
            String sourceSha256,
            String json) {
        this.sourceSizeBytes = sourceSizeBytes;
        this.sourceSha256 = sourceSha256;
        this.json = json;
        this.parser = new BirdSchemaDescriptionParser();
        this.descriptions = new ConcurrentHashMap<>();
    }

    public static BirdSchemaDescriptionCatalog fromLockedFile(
            Path path,
            long expectedSizeBytes,
            String expectedSha256) {
        Objects.requireNonNull(path, "path 不能为空");
        if (expectedSizeBytes <= 0) {
            throw new IllegalArgumentException("expectedSizeBytes 必须大于 0");
        }
        String expectedHash = requireSha256(expectedSha256);

        byte[] bytes;
        try {
            bytes = Files.readAllBytes(path);
        } catch (IOException e) {
            throw new IllegalStateException("无法读取 BIRD Schema 文件：" + path, e);
        }
        if (bytes.length != expectedSizeBytes) {
            throw new IllegalArgumentException(
                    "BIRD Schema 文件大小不一致：expected=" + expectedSizeBytes
                            + ", actual=" + bytes.length);
        }

        String actualHash = sha256(bytes);
        if (!actualHash.equals(expectedHash)) {
            throw new IllegalArgumentException(
                    "BIRD Schema 文件 SHA-256 不一致：expected=" + expectedHash
                            + ", actual=" + actualHash);
        }

        return new BirdSchemaDescriptionCatalog(
                expectedSizeBytes,
                actualHash,
                decodeUtf8(bytes));
    }

    public BirdSchemaDescription select(String dbId) {
        String targetDbId = requireText(dbId, "dbId");
        return descriptions.computeIfAbsent(
                targetDbId,
                id -> parser.parse(json, id));
    }

    public long sourceSizeBytes() {
        return sourceSizeBytes;
    }

    public String sourceSha256() {
        return sourceSha256;
    }

    private static String decodeUtf8(byte[] bytes) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            throw new IllegalArgumentException("BIRD Schema 文件不是有效 UTF-8", e);
        }
    }

    private static String sha256(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("JVM 不支持 SHA-256", e);
        }
    }

    private static String requireSha256(String value) {
        String hash = requireText(value, "expectedSha256").toLowerCase(Locale.ROOT);
        if (!SHA_256.matcher(hash).matches()) {
            throw new IllegalArgumentException("expectedSha256 必须是 64 位十六进制 SHA-256");
        }
        return hash;
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " 不能为空");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " 不能为空白");
        }
        return trimmed;
    }
}
