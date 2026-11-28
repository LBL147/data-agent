package com.pangruixin.llm.mentor.agentx.eval.prompt;

/**
 * Immutable prompt artifact assembled for exactly one BIRD evaluation target.
 */
public record BirdPrompt(
        String targetId,
        String dbId,
        String schemaHash,
        String contractVersion,
        String text) {

    public BirdPrompt {
        targetId = requireText(targetId, "targetId");
        dbId = requireText(dbId, "dbId");
        schemaHash = requireText(schemaHash, "schemaHash");
        contractVersion = requireText(contractVersion, "contractVersion");
        text = requireText(text, "text");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " 不能为空");
        }
        return value.trim();
    }
}
