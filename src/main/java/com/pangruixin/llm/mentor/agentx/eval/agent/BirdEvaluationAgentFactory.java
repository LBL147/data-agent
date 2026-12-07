package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.agentx.ai.core.agent.ReactAgent;
import com.agentx.ai.core.hook.BeforeReasoningEvent;
import com.agentx.ai.core.hook.BeforeToolExecutionEvent;
import com.agentx.ai.core.hook.ErrorEvent;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfig;
import com.pangruixin.llm.mentor.agentx.eval.prompt.BirdPrompt;
import com.pangruixin.llm.mentor.agentx.eval.prompt.BirdPromptBuilder;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;

import java.util.HashMap;
import java.util.Objects;

/**
 * Builds the isolated BIRD evaluation Agent from explicit evaluation inputs.
 *
 * <p>The factory deliberately avoids Spring, the business prompt, session
 * persistence, the primary DataSource, deferred tool search, and every
 * business tool. It only assembles the four callbacks bound to one evaluation
 * Schema snapshot.</p>
 */
public final class BirdEvaluationAgentFactory {

    public static final String AGENT_NAME = "bird-mini-dev-evaluation";
    public static final String AGENT_DESCRIPTION =
            "Isolated BIRD Mini-Dev Text-to-SQL evaluation agent";
    public static final int MIN_ROUNDS = 1;
    public static final int MAX_ROUNDS = 100;

    private BirdEvaluationAgentFactory() {
    }

    public static ReactAgent create(
            BenchmarkBirdConfig config,
            EvaluationSchemaSnapshot snapshot,
            ChatModel chatModel,
            EvaluationDataSourceManager dataSources,
            ExplainPrecheckService explainPrecheck,
            ReadOnlyQueryRunner queryRunner,
            String question,
            String evidence,
            int maxRounds) {
        return create(config, snapshot, chatModel, dataSources, explainPrecheck, queryRunner,
                question, evidence, maxRounds, null);
    }

    static ReactAgent create(
            BenchmarkBirdConfig config, EvaluationSchemaSnapshot snapshot, ChatModel chatModel,
            EvaluationDataSourceManager dataSources, ExplainPrecheckService explainPrecheck,
            ReadOnlyQueryRunner queryRunner, String question, String evidence, int maxRounds, BirdRunBudget budget) {
        Objects.requireNonNull(config, "config 不能为空");
        Objects.requireNonNull(snapshot, "snapshot 不能为空");
        Objects.requireNonNull(chatModel, "chatModel 不能为空");
        Objects.requireNonNull(dataSources, "dataSources 不能为空");
        Objects.requireNonNull(explainPrecheck, "explainPrecheck 不能为空");
        Objects.requireNonNull(queryRunner, "queryRunner 不能为空");

        validateRounds(maxRounds);

        BirdPrompt prompt = buildPrompt(config, snapshot, question, evidence);
        BirdEvaluationToolset toolset = BirdEvaluationToolset.create(
                config, snapshot, dataSources, explainPrecheck, queryRunner, budget);
        ToolCallback[] tools = toolset.toolCallbacks();

        var builder = ReactAgent.builder()
                .name(AGENT_NAME)
                .description(AGENT_DESCRIPTION)
                .chatModel(chatModel)
                .instructions(prompt.text())
                .tools(tools)
                .maxRounds(maxRounds)
                .enableSession(false)
                .enableTrace(false)
                .askUser(false);
        if (budget != null) builder.hooks(event -> {
            if (event instanceof BeforeReasoningEvent reasoning) {
                budget.frameworkRound(reasoning.getRound());
            } else if (event instanceof ErrorEvent error
                    && ("reasoning".equals(error.getPhase()) || "forceFinal".equals(error.getPhase()))) {
                budget.frameworkModelError(error.getPhase(), error.getRetryAttempt(), error.isWillRetry());
            } else if (event instanceof BeforeToolExecutionEvent tool) {
                var context = new HashMap<>(tool.getToolContext().getContext());
                context.put(BirdEvaluationToolset.TOOL_CALL_ID, tool.getToolCallId());
                tool.setToolContext(new ToolContext(context));
            }
            return event;
        });
        return builder.build();
    }

    public static BirdPrompt buildPrompt(BenchmarkBirdConfig config, EvaluationSchemaSnapshot snapshot,
                                         String question, String evidence) {
        validatePromptContract(config, snapshot);
        validateEvidencePolicy(config, evidence);
        return new BirdPromptBuilder(snapshot).build(question, evidence);
    }

    private static void validatePromptContract(
            BenchmarkBirdConfig config,
            EvaluationSchemaSnapshot snapshot) {
        BenchmarkBirdConfig.Target target = Objects.requireNonNull(
                config.requireTarget(snapshot.context().dbId()), "配置目标不能为空");
        if (!target.targetId().equals(snapshot.context().targetId())) {
            throw new IllegalArgumentException(
                    "配置 target_id 与 Schema 快照不一致：" + target.targetId()
                            + " != " + snapshot.context().targetId());
        }
        if (!BirdPromptBuilder.CONTRACT_VERSION.equals(target.promptContract())) {
            throw new IllegalArgumentException(
                    "配置 prompt_contract 与 BIRD 提示词契约不一致");
        }
    }

    private static void validateEvidencePolicy(
            BenchmarkBirdConfig config,
            String evidence) {
        if (evidence == null || evidence.isBlank()) {
            return;
        }
        BenchmarkBirdConfig.Prompt prompt = Objects.requireNonNull(
                config.prompt(), "config.prompt 不能为空");
        BenchmarkBirdConfig.Evidence evidencePolicy = Objects.requireNonNull(
                config.evidence(), "config.evidence 不能为空");
        if (!"allowed".equals(prompt.officialEvidence())
                || !Boolean.TRUE.equals(evidencePolicy.officialEvidenceAllowed())) {
            throw new IllegalArgumentException("配置不允许 official evidence");
        }
    }

    private static void validateRounds(int maxRounds) {
        if (maxRounds < MIN_ROUNDS || maxRounds > MAX_ROUNDS) {
            throw new IllegalArgumentException(
                    "maxRounds 必须在 " + MIN_ROUNDS + " 到 " + MAX_ROUNDS + " 之间");
        }
    }
}
