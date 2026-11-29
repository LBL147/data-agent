package com.pangruixin.llm.mentor.agentx.eval.config;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.util.List;

/**
 * Draft benchmark configuration for the isolated BIRD evaluation target.
 *
 * <p>The record intentionally contains no connection string or credential.
 * Targets are referenced by target_id and resolved by the evaluation target
 * registry.</p>
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record BenchmarkBirdConfig(
        String configVersion,
        String profile,
        String status,
        List<Target> targets,
        Prompt prompt,
        Tools tools,
        SqlPolicy sqlPolicy,
        Evidence evidence,
        List<String> pendingVerification) {

    public BenchmarkBirdConfig {
        targets = targets == null ? null : List.copyOf(targets);
    }

    public Target requireTarget(String dbId) {
        if (dbId == null || dbId.isBlank()) {
            throw new IllegalArgumentException("dbId 不能为空");
        }
        if (targets == null) {
            throw new IllegalArgumentException("targets 不能为空");
        }
        return targets.stream()
                .filter(target -> dbId.trim().equals(target.dbId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "benchmark-bird 未配置 db_id：" + dbId));
    }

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
