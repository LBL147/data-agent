package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;
import reactor.netty.http.client.HttpClient;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BirdBudgetedChatModelTest {
    @Test
    void continuousChunksDoNotExtendTheModelDeadline() {
        var chunks = new AtomicInteger();
        var response = new ChatResponse(List.of(new Generation(new AssistantMessage("part"))));
        var stream = Flux.interval(Duration.ofMillis(20)).map(index -> response);
        ChatModel delegate = new ChatModel() {
            @Override public ChatResponse call(Prompt prompt) { return response; }
            @Override public Flux<ChatResponse> stream(Prompt prompt) { return stream; }
        };
        var client = HttpClient.create();
        var budget = new BirdRunBudget("fixed-request-deadline",
                new BirdRunBudget.Limits(Duration.ofSeconds(5), 8, 9, Duration.ofMillis(500), 3), System::nanoTime);
        var wrapped = BirdBudgetedChatModel.create(budget, client, ignored -> delegate);
        var stopped = assertThrows(BirdRunBudget.Stopped.class, () -> wrapped.stream(new Prompt("fixture"))
                .doOnNext(ignored -> chunks.incrementAndGet()).blockLast(Duration.ofSeconds(4)));
        assertEquals(BirdRunBudget.Reason.MODEL_TIMEOUT, stopped.reason());
        assertTrue(chunks.get() > 1);
    }

    @Test
    void budgetContextReachesTheRealEvaluationHttpClient() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/chat/completions", exchange -> {
            try (exchange) {
                exchange.getRequestBody().readAllBytes();
                byte[] body = ("data: {\"id\":\"local\",\"object\":\"chat.completion.chunk\",\"created\":1,"
                        + "\"model\":\"deepseek-chat\",\"choices\":[{\"index\":0,\"delta\":{\"role\":\"assistant\","
                        + "\"content\":\"ok\"},\"finish_reason\":\"stop\"}]}\n\ndata: [DONE]\n\n")
                        .getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/event-stream");
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
            }
        });
        server.start();
        try {
            var budget = new BirdRunBudget("model-probe");
            var chat = BirdEvaluationAgentRealModelSmokeTest.deepSeekChatModel("local-test-key",
                    "http://127.0.0.1:" + server.getAddress().getPort(), "deepseek-chat", budget);
            var responses = Objects.requireNonNull(chat.stream(new Prompt("one local response"))
                    .collectList().block(Duration.ofSeconds(8)));
            assertTrue(responses.stream().anyMatch(item -> item.getResult() != null
                    && "ok".equals(item.getResult().getOutput().getText())));
            var events = budget.events();
            var logical = events.stream().filter(row -> "model_call_start".equals(row.get("event")))
                    .findFirst().orElseThrow();
            var http = events.stream().filter(row -> "http_send_start".equals(row.get("event")))
                    .findFirst().orElseThrow();
            assertEquals(logical.get("call_id"), http.get("model_call_id"));
        } finally {
            server.stop(0);
        }
    }
}
