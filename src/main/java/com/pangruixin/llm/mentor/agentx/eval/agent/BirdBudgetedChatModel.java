package com.pangruixin.llm.mentor.agentx.eval.agent;

import io.netty.handler.timeout.ReadTimeoutException;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.netty.http.client.HttpClient;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

/** Applies one evaluation budget to the ChatModel and the HTTP client it uses. */
final class BirdBudgetedChatModel implements ChatModel {
    private static final Object MODEL_CALL = new Object();
    // AgentX 1.0.1-M2 adds this synthetic tool response when forceFinalStream skips tools.
    private static final String SKIPPED_AT_ROUND_LIMIT = "Agent maximum rounds reached. Tool execution skipped.";

    private final ChatModel delegate;
    private final BirdRunBudget budget;
    private final Transport transport;

    private BirdBudgetedChatModel(ChatModel delegate, BirdRunBudget budget, Transport transport) {
        this.delegate = delegate;
        this.budget = budget;
        this.transport = transport;
    }

    static ChatModel create(BirdRunBudget budget, HttpClient client, Function<HttpClient, ChatModel> factory) {
        var transport = new Transport(budget);
        return new BirdBudgetedChatModel(factory.apply(transport.configure(client)), budget, transport);
    }

    @Override
    public ChatOptions getDefaultOptions() {
        return delegate.getDefaultOptions();
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        return withinBudget(prompt, call -> Flux.defer(() -> delegate.stream(prompt)));
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        return withinBudget(prompt, call -> Mono.fromCallable(() -> {
            // RestClient starts a separate reactive chain, so it cannot read WebClient's Reactor Context.
            if (!transport.syncCall.compareAndSet(null, call)) {
                throw budget.reject("model_call", call.activity().id(), Map.of("detail", "concurrent_sync_calls"),
                        BirdRunBudget.Reason.RUN_FAILED);
            }
            try {
                budget.modelRemaining(call);
                return delegate.call(prompt);
            } finally {
                transport.syncCall.compareAndSet(call, null);
                budget.record("model_sync_returned", call.activity().id(), Map.of());
            }
        }).flux()).subscribeOn(Schedulers.boundedElastic()).singleOrEmpty().block();
    }

    private Flux<ChatResponse> withinBudget(Prompt prompt, Function<BirdRunBudget.ModelCall, Flux<ChatResponse>> source) {
        return Flux.defer(() -> {
            var call = budget.startModel(purpose(prompt));
            return Flux.defer(() -> {
                var timeout = Mono.delay(budget.modelRemaining(call))
                        .flatMap(ignored -> Mono.error(budget.stop(call.timeoutReason(), call.activity().id())));
                return source.apply(call)
                        .takeUntilOther(timeout)
                        .takeUntilOther(budget.stopSignal().flatMap(Mono::error));
            }).contextWrite(context -> context.put(MODEL_CALL, call))
                    .doOnError(error -> observeModelError(call, error))
                    .doFinally(signal -> budget.finish(call.activity(), signal.name().toLowerCase(java.util.Locale.ROOT),
                            Map.of("boundary", "model_subscription")));
        });
    }

    private void observeModelError(BirdRunBudget.ModelCall call, Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof ReadTimeoutException) {
                budget.stop(BirdRunBudget.Reason.MODEL_READ_TIMEOUT, call.activity().id());
                break;
            }
        }
        budget.record("model_error", call.activity().id(), Map.of("exception", error.getClass().getSimpleName()));
    }

    private static String purpose(Prompt prompt) {
        var messages = prompt.getInstructions();
        for (int index = messages.size() - 1; index >= 0; index--) {
            if (messages.get(index) instanceof ToolResponseMessage response) {
                if (response.getResponses().stream().anyMatch(it -> SKIPPED_AT_ROUND_LIMIT.equals(it.responseData()))) {
                    return "forceFinalStream";
                }
                break;
            }
        }
        return "round";
    }

    private static final class Transport {
        private final BirdRunBudget budget;
        private final AtomicReference<BirdRunBudget.ModelCall> syncCall = new AtomicReference<>();
        private final Map<String, BirdRunBudget.Activity> requests = new ConcurrentHashMap<>();

        private Transport(BirdRunBudget budget) {
            this.budget = budget;
        }

        private HttpClient configure(HttpClient client) {
            return client.disableRetry(true)
                    .doOnRequest((request, connection) -> {
                        String id = request.requestId();
                        BirdRunBudget.ModelCall call = request.currentContextView().getOrDefault(MODEL_CALL, syncCall.get());
                        if (call == null) {
                            throw budget.reject("http_send", id, Map.of("detail", "missing_model_call"),
                                    BirdRunBudget.Reason.RUN_FAILED);
                        }
                        var activity = budget.startHttp(call, id);
                        requests.put(id, activity);
                        connection.onTerminate().doFinally(signal -> {
                            requests.remove(id, activity);
                            budget.finish(activity, "local_exchange_ended",
                                    Map.of("resource_release", "unknown", "remote_status", "unknown"));
                        }).subscribe();
                        budget.cancelOnStop(activity, () -> connection.channel().eventLoop().submit(() -> {
                            if (connection.isDisposed()) return false;
                            connection.dispose();
                            return true;
                        }).syncUninterruptibly().getNow());
                    })
                    .doAfterRequest((request, connection) -> {
                        var activity = requests.get(request.requestId());
                        if (activity != null) budget.httpSent(activity);
                    })
                    .doAfterResponseSuccess((response, connection) -> budget.record("http_response_completed",
                            response.requestId(), Map.of("status_code", response.status().code())));
        }
    }
}
