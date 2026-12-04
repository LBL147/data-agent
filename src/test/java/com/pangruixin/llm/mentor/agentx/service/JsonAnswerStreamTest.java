package com.pangruixin.llm.mentor.agentx.service;

import com.agentx.ai.core.agent.ReactAgent;
import com.agentx.ai.core.hook.AfterReasoningEvent;
import com.agentx.ai.core.hook.AgentHook;
import com.agentx.ai.core.model.AgentStreamEvent;
import com.agentx.ai.core.model.RunnableParams;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.annotation.Tool;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class JsonAnswerStreamTest {
    private static final String PROGRESS = "先查询数据。";
    private static final String CALL_ID = "fixture-lookup";
    private static final ObjectMapper JSON = new ObjectMapper();

    static Stream<Arguments> businessAnswers() {
        String growth = """
                {"base_amount":0,"current_amount":9.98,"growth_rate_pct":null,"reason_code":"zero_baseline"}
                """.strip();
        String union = """
                {"rows":[{"kind":"payment","record_id":86,"user_id":20},{"kind":"rental","record_id":1297,"user_id":20}]}
                """.strip();
        return Stream.of(Arguments.of(growth, growth), Arguments.of("```json\n" + union + "\n```", union));
    }

    @ParameterizedTest
    @MethodSource("businessAnswers")
    void retainsOriginalEventsAndAddsOnlyTheValidatedLastRound(String finalText, String expected) throws Exception {
        var rounds = new CopyOnWriteArrayList<AfterReasoningEvent>();
        List<Object> events = simulate(true, finalText, rounds);

        assertTrue(originalText(events).contains(PROGRESS));
        assertTrue(originalText(events).contains(finalText));
        var selected = answerEvents(events);
        assertEquals(1, selected.size());
        assertEquals("FinalAnswer", selected.getFirst().type());
        assertEquals(JSON.readTree(expected), JSON.readTree(selected.getFirst().content()));
        assertEquals(selected.getFirst(), events.get(events.size() - 2));
        assertInstanceOf(AgentStreamEvent.Complete.class, events.getLast());
        assertTrue(events.stream().anyMatch(e -> e instanceof AgentStreamEvent.ToolStart start
                && CALL_ID.equals(start.toolCallId())));
        assertTrue(events.stream().anyMatch(e -> e instanceof AgentStreamEvent.ToolEnd end
                && CALL_ID.equals(end.toolCallId()) && end.result().contains("fixture-result")));
        assertTrue(rounds.stream().anyMatch(round -> round.getToolCalls().stream().anyMatch(call -> CALL_ID.equals(call.id()))));
        assertTrue(rounds.stream().anyMatch(round -> finalText.equals(round.getText())));
    }

    @ParameterizedTest
    @ValueSource(strings = {"extra {}", "{} extra", "{} {}", "[]", "{\"a\":1,\"a\":2}"})
    void rejectsAnInvalidEntireFinalPayloadWithoutRemovingItFromTheStream(String invalid) {
        var events = simulate(true, invalid, new CopyOnWriteArrayList<>());
        assertTrue(originalText(events).contains(invalid));
        assertEquals(List.of("FinalAnswerError"), answerEvents(events).stream().map(JsonAnswerStream.OutputEvent::type).toList());
        assertInstanceOf(AgentStreamEvent.Complete.class, events.getLast());
    }

    @Test
    void preservesReceivedEventsOnInterruptionWithoutPublishingAnAnswer() {
        var initial = new AgentStreamEvent.Text("partial");
        var signals = JsonAnswerStream.open(true, hook -> Flux.concat(
                Flux.just(initial), Flux.error(new IllegalStateException("interrupted"))))
                .materialize().collectList().block(Duration.ofSeconds(3));

        assertNotNull(signals);
        assertEquals(initial, signals.getFirst().get());
        assertTrue(signals.getLast().isOnError());
    }

    @Test
    void leavesOrdinaryStreamingUnchanged() {
        var events = simulate(false, "ordinary final text", new CopyOnWriteArrayList<>());
        assertEquals(PROGRESS + "ordinary final text", originalText(events));
        assertTrue(answerEvents(events).isEmpty());
        assertInstanceOf(AgentStreamEvent.Complete.class, events.getLast());
    }

    private static List<Object> simulate(boolean jsonAnswer, String finalText, List<AfterReasoningEvent> rounds) {
        ChatModel model = mock(ChatModel.class);
        var toolCall = new AssistantMessage.ToolCall(CALL_ID, "function", "fixtureLookup", "{}");
        var toolMessage = AssistantMessage.builder().content("").toolCalls(List.of(toolCall)).build();
        when(model.stream(any(Prompt.class))).thenReturn(
                Flux.just(response(new AssistantMessage(PROGRESS)), response(toolMessage)),
                Flux.just(response(new AssistantMessage(finalText))));
        AgentHook inspect = event -> {
            if (event instanceof AfterReasoningEvent round) {
                rounds.add(round);
            }
            return event;
        };
        var events = JsonAnswerStream.open(jsonAnswer, answerHook -> {
            var builder = ReactAgent.builder().chatModel(model).maxRounds(4).tools(ToolCallbacks.from(new Fixture()));
            builder.hooks(answerHook == null ? List.of(inspect) : List.of(inspect, answerHook));
            return builder.build().streamForResult("fixture question", RunnableParams.empty());
        }).collectList().block(Duration.ofSeconds(10));
        verify(model, times(2)).stream(any(Prompt.class));
        return events;
    }

    private static ChatResponse response(AssistantMessage text) {
        return new ChatResponse(List.of(new Generation(text)));
    }

    private static List<JsonAnswerStream.OutputEvent> answerEvents(List<Object> events) {
        return events.stream().filter(JsonAnswerStream.OutputEvent.class::isInstance)
                .map(JsonAnswerStream.OutputEvent.class::cast).toList();
    }

    private static String originalText(List<Object> events) {
        return events.stream().filter(AgentStreamEvent.Text.class::isInstance)
                .map(AgentStreamEvent.Text.class::cast).map(AgentStreamEvent.Text::content)
                .collect(java.util.stream.Collectors.joining());
    }

    public static class Fixture {
        @Tool(name = "fixtureLookup", description = "Read the saved synthetic analysis result.")
        public String lookup() {
            return "fixture-result";
        }
    }
}
