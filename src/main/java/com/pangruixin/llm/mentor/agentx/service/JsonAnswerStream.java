package com.pangruixin.llm.mentor.agentx.service;

import com.agentx.ai.core.hook.AfterCallEvent;
import com.agentx.ai.core.hook.AgentHook;
import com.agentx.ai.core.model.AgentStreamEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.json.JsonMapper;
import reactor.core.publisher.Flux;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.regex.Pattern;

/** Adds a validated answer to the original stream when JSON output is requested. */
public final class JsonAnswerStream {
    private static final Pattern FENCE = Pattern.compile("\\A```(?:json)?\\s*(.*?)\\s*```\\z",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final ObjectReader JSON = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .build().reader();

    private JsonAnswerStream() {
    }

    public static Flux<Object> open(boolean jsonAnswer, Function<AgentHook, Flux<AgentStreamEvent>> start) {
        if (!jsonAnswer) {
            return start.apply(null).cast(Object.class);
        }
        return Flux.defer(() -> {
            var finalText = new AtomicReference<String>();
            AgentHook hook = event -> {
                if (event instanceof AfterCallEvent completed) {
                    finalText.set(completed.getFinalAnswer());
                }
                return event;
            };
            return start.apply(hook).concatMap(event -> {
                if (event instanceof AgentStreamEvent.Complete) {
                    return Flux.just(validate(finalText.get()), event);
                }
                return Flux.just(event);
            });
        });
    }

    private static OutputEvent validate(String answer) {
        if (answer != null) {
            String candidate = answer.strip();
            var fence = FENCE.matcher(candidate);
            if (fence.matches()) {
                candidate = fence.group(1);
            }
            try {
                JsonNode object = JSON.readTree(candidate);
                if (object != null && object.isObject()) {
                    return new OutputEvent("FinalAnswer", object.toString());
                }
            } catch (JsonProcessingException ignored) {
                // Preserve the upstream text and record a separate format failure.
            }
        }
        return new OutputEvent("FinalAnswerError", "末轮回答必须恰好是一个 JSON 对象。");
    }

    public record OutputEvent(String type, String content) {
    }
}
