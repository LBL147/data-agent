package com.pangruixin.llm.mentor.agentx.eval.targets;

import java.net.URI;
import java.util.Objects;

/**
 * Immutable description of one benchmark target.
 *
 * <p>The record deliberately stores a password-file path, never the password value,
 * so logging a target cannot leak the read-only credential.</p>
 */
public record EvaluationTarget(
        String targetId,
        String dbId,
        String connectionProfileId,
        String jdbcUrl,
        String username,
        String passwordFile,
        String expectedDatabase,
        String expectedHost,
        int expectedPort,
        EvaluationSchemaRef schema) {

    private static final String JDBC_PREFIX = "jdbc:";

    public EvaluationTarget {
        targetId = requireText(targetId, "targetId");
        dbId = requireText(dbId, "dbId");
        connectionProfileId = requireText(connectionProfileId, "connectionProfileId");
        jdbcUrl = requireText(jdbcUrl, "jdbcUrl");
        username = requireText(username, "username");
        passwordFile = requireText(passwordFile, "passwordFile");
        expectedDatabase = requireText(expectedDatabase, "expectedDatabase");
        expectedHost = requireText(expectedHost, "expectedHost");
        Objects.requireNonNull(schema, "schema 不能为空");

        if (expectedPort <= 0 || expectedPort > 65535) {
            throw new IllegalArgumentException("expectedPort 必须在 1-65535 之间");
        }
        if (!dbId.equals(expectedDatabase)) {
            throw new IllegalArgumentException("dbId 与 expectedDatabase 必须一致");
        }
        if (!schema.schemaName().equals(expectedDatabase)) {
            throw new IllegalArgumentException("schema.schemaName 与 expectedDatabase 必须一致");
        }
        if (!isLoopbackHost(expectedHost)) {
            throw new IllegalArgumentException("评测目标只允许 loopback host");
        }
        if (!jdbcUrl.startsWith(JDBC_PREFIX)) {
            throw new IllegalArgumentException("jdbcUrl 必须以 jdbc: 开头");
        }

        URI uri;
        try {
            uri = URI.create(jdbcUrl.substring(JDBC_PREFIX.length()));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("jdbcUrl 无法解析", ex);
        }
        if (!"mysql".equalsIgnoreCase(uri.getScheme())) {
            throw new IllegalArgumentException("只允许 MySQL JDBC URL");
        }
        if (!expectedHost.equalsIgnoreCase(uri.getHost())) {
            throw new IllegalArgumentException("jdbcUrl host 与 expectedHost 不一致");
        }
        if (uri.getPort() != expectedPort) {
            throw new IllegalArgumentException("jdbcUrl port 与 expectedPort 不一致");
        }
        if (!("/" + expectedDatabase).equals(uri.getPath())) {
            throw new IllegalArgumentException("jdbcUrl database 与 expectedDatabase 不一致");
        }
    }

    @Override
    public String toString() {
        return "EvaluationTarget["
                + "targetId=" + targetId
                + ", dbId=" + dbId
                + ", connectionProfileId=" + connectionProfileId
                + ", jdbcUrl=" + jdbcUrl
                + ", username=" + username
                + ", expectedDatabase=" + expectedDatabase
                + ", expectedHost=" + expectedHost
                + ", expectedPort=" + expectedPort
                + ", schemaKey=" + schema.cacheKey()
                + ']';
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " 不能为空");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " 不能为空白");
        }
        return trimmed;
    }

    private static boolean isLoopbackHost(String host) {
        return "127.0.0.1".equals(host)
                || "localhost".equalsIgnoreCase(host)
                || "::1".equals(host);
    }
}
