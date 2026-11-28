package com.pangruixin.llm.mentor.agentx.eval.config;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.util.List;

/**
 * Draft benchmark configuration for the isolated BIRD evaluation target.
 *
 * <p>The record intentionally contains no connection string or credential.
 * The target is referenced by target_id and resolved by the evaluation target
 * registry.</p>
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record BenchmarkBirdConfig(
        String configVersion,
        String profile,
        String status,
        Target target,
        Prompt prompt,
        Tools tools,
        SqlPolicy sqlPolicy,
        Evidence evidence,
        List<String> pendingVerification) {

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Target(
            String targetId,
            String dbId,
            String schemaPolicy,
            String promptContract) {
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Prompt(
            String identity,
            String officialEvidence,
            String businessGlossary,
            String currentTime,
            String skills,
            String sessionFiles,
            Integer maxPromptCodePoints) {
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Tools(
            List<String> allowed,
            List<String> forbidden,
            Boolean deferredToolSearch) {
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record SqlPolicy(
            Boolean readOnly,
            Boolean allowMultiStatement,
            Boolean dangerousStatementProtection,
            MaxJoins maxJoins,
            Limit limit,
            ExplainPrecheck explainPrecheck) {
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record MaxJoins(
            Integer businessDefault,
            Integer benchmarkEffective,
            String verificationStatus) {
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Limit(
            Integer probeMaxRows,
            Boolean finalSqlAutoLimit,
            String verificationStatus) {
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record ExplainPrecheck(
            String mode,
            Boolean silentRewrite,
            String verificationStatus) {
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Evidence(
            Boolean officialEvidenceAllowed,
            Boolean goldSqlAllowed) {
    }
}
