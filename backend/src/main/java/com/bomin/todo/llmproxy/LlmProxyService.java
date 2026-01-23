package com.bomin.todo.llmproxy;

import com.bomin.todo.llmproxy.dto.ChatCompletionRequest;
import com.bomin.todo.llmproxy.dto.ChatMessage;
import com.bomin.todo.llmproxy.dto.ContinueChatRequest;
import com.bomin.todo.llmproxy.dto.LlmProxyStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class LlmProxyService {
    // [PATCH:continue-llm-proxy] relay streaming responses from upstream LLM
    private static final String DONE_SIGNAL = "[DONE]";
    private static final Logger logger = LoggerFactory.getLogger(LlmProxyService.class);

    private final LlmProxyProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final AtomicReference<LlmProxyStatus> lastStatus;

    public LlmProxyService(LlmProxyProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(properties.getTimeout().getConnectMs()))
                .build();
        this.lastStatus = new AtomicReference<>(buildStatus("idle", null, null));
    }

    public void streamOpenAi(ChatCompletionRequest request, OutputStream outputStream) {
        ChatCompletionRequest payload = normalizeChatRequest(request);
        streamUpstream(payload, outputStream, true);
    }

    public void streamContinue(ContinueChatRequest request, OutputStream outputStream) {
        ChatCompletionRequest payload = normalizeContinueRequest(request);
        streamUpstream(payload, outputStream, false);
    }

    public LlmProxyStatus getLastStatus() {
        return lastStatus.get();
    }

    private ChatCompletionRequest normalizeChatRequest(ChatCompletionRequest request) {
        String model = request.model();
        if (model == null || model.isBlank()) {
            model = properties.getUpstream().getModel();
        }
        Boolean stream = request.stream();
        if (stream == null) {
            stream = true;
        }
        List<ChatMessage> messages = request.messages();
        if (messages == null) {
            messages = List.of(new ChatMessage("user", ""));
        }
        return new ChatCompletionRequest(model, messages, stream, request.temperature());
    }

    private ChatCompletionRequest normalizeContinueRequest(ContinueChatRequest request) {
        String prompt = request.prompt() == null ? "" : request.prompt();
        String model = request.model();
        if (model == null || model.isBlank()) {
            model = properties.getUpstream().getModel();
        }
        List<ChatMessage> messages = List.of(new ChatMessage("user", prompt));
        Boolean stream = request.stream();
        if (stream == null) {
            stream = true;
        }
        return new ChatCompletionRequest(model, messages, stream, null);
    }

    private void streamUpstream(ChatCompletionRequest payload, OutputStream outputStream, boolean openAiMode) {
        if (properties.getMock().isEnabled()) {
            updateStatus("mock", null, null);
            streamMock(outputStream, openAiMode);
            return;
        }

        String baseUrl = properties.getUpstream().getBaseUrl();
        if (baseUrl == null || baseUrl.isBlank()) {
            logger.warn("LLM proxy baseUrl missing; returning error SSE");
            updateStatus("error", null, "upstream baseUrl missing");
            streamMockOrError(outputStream, "upstream baseUrl missing", openAiMode);
            return;
        }

        updateStatus("requesting", null, null);
        HttpRequest request = buildRequest(payload);
        try {
            HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() >= 400) {
                logger.warn("LLM proxy upstream error: status={}", response.statusCode());
                updateStatus("upstream_error", response.statusCode(), "upstream error");
                streamMockOrError(outputStream, "upstream error", openAiMode);
                return;
            }
            updateStatus("upstream_ok", response.statusCode(), null);
            relayStream(response.body(), outputStream);
            updateStatus("stream_done", response.statusCode(), null);
        } catch (Exception ex) {
            logger.warn("LLM proxy upstream request failed", ex);
            updateStatus("upstream_failed", null, ex.getMessage());
            streamMockOrError(outputStream, "upstream request failed", openAiMode);
        }
    }

    private HttpRequest buildRequest(ChatCompletionRequest payload) {
        String baseUrl = properties.getUpstream().getBaseUrl();
        String path = properties.getUpstream().getChatPath();
        String target = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String fullPath = path.startsWith("/") ? path : "/" + path;

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(target + fullPath))
                .timeout(Duration.ofMillis(properties.getTimeout().getReadMs()))
                .header("Content-Type", "application/json")
                .header("Accept", "text/event-stream");

        String apiKey = properties.getUpstream().getApiKey();
        if (apiKey != null && !apiKey.isBlank()) {
            builder.header("Authorization", "Bearer " + apiKey);
        }

        String json = "{}";
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (Exception ignored) {
        }

        return builder.POST(HttpRequest.BodyPublishers.ofString(json)).build();
    }

    private void relayStream(InputStream inputStream, OutputStream outputStream) {
        try (
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))
        ) {
            String line;
            boolean doneSent = false;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String payload = line.startsWith("data:") ? line.substring(5).trim() : line.trim();
                if (payload.isBlank()) {
                    continue;
                }
                if (DONE_SIGNAL.equals(payload)) {
                    writeSse(writer, DONE_SIGNAL);
                    doneSent = true;
                    break;
                }
                writeSse(writer, payload);
            }
            if (!doneSent) {
                writeSse(writer, DONE_SIGNAL);
            }
        } catch (Exception ex) {
            logger.warn("LLM proxy relay failed", ex);
            updateStatus("relay_failed", null, ex.getMessage());
        }
    }

    private void streamMockOrError(OutputStream outputStream, String message, boolean openAiMode) {
        if (properties.getMock().isEnabled()) {
            streamMock(outputStream, openAiMode);
            return;
        }
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {
            writeSse(writer, objectMapper.writeValueAsString(Map.of("error", message)));
            writeSse(writer, DONE_SIGNAL);
        } catch (Exception ignored) {
        }
    }

    private void streamMock(OutputStream outputStream, boolean openAiMode) {
        String sentence = "Mock streaming response from gpt-oss-120b";
        String[] parts = sentence.split(" ");
        List<String> tokens = new ArrayList<>();
        for (String part : parts) {
            tokens.add(part + " ");
        }

        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {
            for (String token : tokens) {
                String payload = openAiMode
                        ? buildOpenAiDelta(token)
                        : token;
                writeSse(writer, payload);
                Thread.sleep(Math.max(60, properties.getMock().getTokenIntervalMs()));
            }
            writeSse(writer, DONE_SIGNAL);
        } catch (Exception ex) {
            logger.warn("LLM proxy mock stream failed", ex);
        }
    }

    private String buildOpenAiDelta(String token) {
        try {
            return objectMapper.writeValueAsString(
                    Map.of(
                            "choices",
                            List.of(
                                    Map.of(
                                            "delta",
                                            Map.of("content", token)
                                    )
                            )
                    )
            );
        } catch (Exception ex) {
            return token;
        }
    }

    private void writeSse(BufferedWriter writer, String payload) throws Exception {
        writer.write("data: " + payload);
        writer.write("\n\n");
        writer.flush();
    }

    private void updateStatus(String event, Integer statusCode, String error) {
        lastStatus.set(buildStatus(event, statusCode, error));
    }

    private LlmProxyStatus buildStatus(String event, Integer statusCode, String error) {
        String baseUrl = properties.getUpstream().getBaseUrl();
        String chatPath = properties.getUpstream().getChatPath();
        String mode = properties.getMock().isEnabled() ? "mock" : "upstream";
        return new LlmProxyStatus(
                Instant.now().toString(),
                mode,
                baseUrl == null ? "" : baseUrl,
                chatPath == null ? "" : chatPath,
                statusCode,
                error,
                event
        );
    }
}
