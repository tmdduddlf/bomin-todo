package com.bomin.todo.llmproxy;

import com.bomin.todo.llmproxy.dto.ChatCompletionRequest;
import com.bomin.todo.llmproxy.dto.ChatMessage;
import com.bomin.todo.llmproxy.dto.ContinueChatRequest;
import com.bomin.todo.llmproxy.dto.LlmProxyStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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

    public void streamOpenAi(ChatCompletionRequest request, SseEmitter emitter) {
        String requestId = newRequestId();
        // Build a normalized OpenAI-compatible payload.
        ChatCompletionRequest payload = new ChatCompletionRequest();
        String model = request.getModel();
        if (model == null || model.isBlank()) {
            model = properties.getUpstream().getModel();
        }
        payload.setModel(model);
        Boolean stream = request.getStream();
        if (stream == null) {
            stream = Boolean.TRUE;
        }
        payload.setStream(stream);
        List<ChatMessage> messages = request.getMessages();
        if (messages == null) {
            messages = new ArrayList<>();
            messages.add(new ChatMessage("user", ""));
        }
        payload.setMessages(messages);
        payload.setTemperature(request.getTemperature());

        // Use mock stream if enabled.
        if (properties.getMock().isEnabled()) {
            logger.info("[LLM {}] mock streaming enabled", requestId);
            updateStatus("mock", null, null);
            streamMock(emitter, true);
            return;
        }

        // Validate upstream config.
        String baseUrl = properties.getUpstream().getBaseUrl();
        if (baseUrl == null || baseUrl.isBlank()) {
            logger.warn("[LLM {}] upstream baseUrl missing; returning error SSE", requestId);
            updateStatus("error", null, "upstream baseUrl missing");
            streamMockOrError(emitter, "upstream baseUrl missing", true);
            return;
        }

        // Call upstream and relay SSE lines.
        String targetUrl = resolveTargetUrl();
        boolean hasApiKey = properties.getUpstream().getApiKey() != null && !properties.getUpstream().getApiKey().isBlank();
        logger.info(
                "[LLM {}] start stream mode=openai url={} model={} hasApiKey={}",
                requestId,
                targetUrl,
                payload.getModel(),
                hasApiKey
        );
        updateStatus("requesting", null, null);
        HttpRequest httpRequest = buildRequest(payload);
        try {
            HttpResponse<InputStream> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() >= 400) {
                String errorBody = readErrorBody(response.body(), 2000);
                logger.warn(
                        "[LLM {}] upstream error: status={} body={}",
                        requestId,
                        response.statusCode(),
                        errorBody
                );
                updateStatus("upstream_error", response.statusCode(), "upstream error");
                streamMockOrError(emitter, "upstream error", true);
                return;
            }
            updateStatus("upstream_ok", response.statusCode(), null);
            relayStream(response.body(), emitter, true);
            updateStatus("stream_done", response.statusCode(), null);
        } catch (Exception ex) {
            logger.warn("[LLM {}] upstream request failed", requestId, ex);
            updateStatus("upstream_failed", null, ex.getMessage());
            streamMockOrError(emitter, "upstream request failed", true);
        }
    }

    public void streamContinue(ContinueChatRequest request, SseEmitter emitter) {
        String requestId = newRequestId();
        // Build a normalized Continue payload.
        ChatCompletionRequest payload = new ChatCompletionRequest();
        String model = request.getModel();
        if (model == null || model.isBlank()) {
            model = properties.getUpstream().getModel();
        }
        payload.setModel(model);
        Boolean stream = request.getStream();
        if (stream == null) {
            stream = Boolean.TRUE;
        }
        payload.setStream(stream);
        String prompt = request.getPrompt() == null ? "" : request.getPrompt();
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("user", prompt));
        payload.setMessages(messages);
        payload.setTemperature(null);

        // Use mock stream if enabled.
        if (properties.getMock().isEnabled()) {
            logger.info("[LLM {}] mock streaming enabled", requestId);
            updateStatus("mock", null, null);
            streamMock(emitter, false);
            return;
        }

        // Validate upstream config.
        String baseUrl = properties.getUpstream().getBaseUrl();
        if (baseUrl == null || baseUrl.isBlank()) {
            logger.warn("[LLM {}] upstream baseUrl missing; returning error SSE", requestId);
            updateStatus("error", null, "upstream baseUrl missing");
            streamMockOrError(emitter, "upstream baseUrl missing", false);
            return;
        }

        // Call upstream and relay SSE lines.
        String targetUrl = resolveTargetUrl();
        boolean hasApiKey = properties.getUpstream().getApiKey() != null && !properties.getUpstream().getApiKey().isBlank();
        logger.info(
                "[LLM {}] start stream mode=continue url={} model={} hasApiKey={}",
                requestId,
                targetUrl,
                payload.getModel(),
                hasApiKey
        );
        updateStatus("requesting", null, null);
        HttpRequest httpRequest = buildRequest(payload);
        try {
            HttpResponse<InputStream> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() >= 400) {
                String errorBody = readErrorBody(response.body(), 2000);
                logger.warn(
                        "[LLM {}] upstream error: status={} body={}",
                        requestId,
                        response.statusCode(),
                        errorBody
                );
                updateStatus("upstream_error", response.statusCode(), "upstream error");
                streamMockOrError(emitter, "upstream error", false);
                return;
            }
            updateStatus("upstream_ok", response.statusCode(), null);
            relayStream(response.body(), emitter, false);
            updateStatus("stream_done", response.statusCode(), null);
        } catch (Exception ex) {
            logger.warn("[LLM {}] upstream request failed", requestId, ex);
            updateStatus("upstream_failed", null, ex.getMessage());
            streamMockOrError(emitter, "upstream request failed", false);
        }
    }

    public LlmProxyStatus getLastStatus() {
        return lastStatus.get();
    }

    private HttpRequest buildRequest(ChatCompletionRequest payload) {
        String baseUrl = properties.getUpstream().getBaseUrl();
        String path = properties.getUpstream().getChatPath();
        if (path == null || path.isBlank()) {
            path = "/v1/chat/completions";
        }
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

    private String resolveTargetUrl() {
        String baseUrl = properties.getUpstream().getBaseUrl();
        String path = properties.getUpstream().getChatPath();
        if (baseUrl == null || baseUrl.isBlank()) {
            return "";
        }
        if (path == null || path.isBlank()) {
            path = "/v1/chat/completions";
        }
        String target = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String fullPath = path.startsWith("/") ? path : "/" + path;
        return target + fullPath;
    }

    private String readErrorBody(InputStream inputStream, int maxChars) {
        if (inputStream == null) {
            return "";
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            StringBuilder builder = new StringBuilder();
            char[] buffer = new char[256];
            int read;
            while ((read = reader.read(buffer)) != -1) {
                builder.append(buffer, 0, read);
                if (builder.length() >= maxChars) {
                    builder.setLength(maxChars);
                    builder.append("…");
                    break;
                }
            }
            return builder.toString();
        } catch (Exception ex) {
            return "failed to read error body";
        }
    }

    private void relayStream(InputStream inputStream, SseEmitter emitter, boolean openAiMode) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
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
                    sendEvent(emitter, DONE_SIGNAL);
                    doneSent = true;
                    break;
                }
                if (openAiMode) {
                    sendEvent(emitter, payload);
                    continue;
                }
                String content = extractContinueContent(payload);
                if (content != null && !content.isBlank()) {
                    sendEvent(emitter, content);
                } else if (!payload.startsWith("{")) {
                    sendEvent(emitter, payload);
                }
            }
            if (!doneSent) {
                sendEvent(emitter, DONE_SIGNAL);
            }
            emitter.complete();
        } catch (Exception ex) {
            logger.warn("LLM proxy relay failed", ex);
            updateStatus("relay_failed", null, ex.getMessage());
            emitter.completeWithError(ex);
        }
    }

    private void streamMockOrError(SseEmitter emitter, String message, boolean openAiMode) {
        if (properties.getMock().isEnabled()) {
            streamMock(emitter, openAiMode);
            return;
        }
        try {
            if (openAiMode) {
                Map<String, Object> errorPayload = new HashMap<>();
                errorPayload.put("error", message);
                sendEvent(emitter, objectMapper.writeValueAsString(errorPayload));
            } else {
                sendEvent(emitter, message);
            }
            sendEvent(emitter, DONE_SIGNAL);
            emitter.complete();
        } catch (Exception ex) {
            emitter.completeWithError(ex);
        }
    }

    private void streamMock(SseEmitter emitter, boolean openAiMode) {
        String sentence = "Mock streaming response from gpt-oss-120b";
        String[] parts = sentence.split(" ");
        List<String> tokens = new ArrayList<>();
        for (String part : parts) {
            tokens.add(part + " ");
        }

        try {
            for (String token : tokens) {
                String payload = openAiMode ? buildOpenAiDelta(token) : token;
                sendEvent(emitter, payload);
                Thread.sleep(Math.max(60L, properties.getMock().getTokenIntervalMs()));
            }
            sendEvent(emitter, DONE_SIGNAL);
            emitter.complete();
        } catch (Exception ex) {
            logger.warn("LLM proxy mock stream failed", ex);
            emitter.completeWithError(ex);
        }
    }

    private String buildOpenAiDelta(String token) {
        try {
            Map<String, Object> delta = new HashMap<>();
            delta.put("content", token);
            Map<String, Object> choice = new HashMap<>();
            choice.put("delta", delta);
            List<Map<String, Object>> choices = new ArrayList<>();
            choices.add(choice);
            Map<String, Object> payload = new HashMap<>();
            payload.put("choices", choices);
            return objectMapper.writeValueAsString(payload);
        } catch (Exception ex) {
            return token;
        }
    }

    private String extractContinueContent(String payload) {
        try {
            Map<?, ?> root = objectMapper.readValue(payload, Map.class);
            Object choicesObj = root.get("choices");
            if (!(choicesObj instanceof List)) {
                return null;
            }
            List<?> choices = (List<?>) choicesObj;
            if (choices.isEmpty()) {
                return null;
            }
            Object firstChoiceObj = choices.get(0);
            if (!(firstChoiceObj instanceof Map)) {
                return null;
            }
            Map<?, ?> firstChoice = (Map<?, ?>) firstChoiceObj;
            Object deltaObj = firstChoice.get("delta");
            if (deltaObj instanceof Map) {
                Map<?, ?> delta = (Map<?, ?>) deltaObj;
                Object content = delta.get("content");
                if (content instanceof String) {
                    return (String) content;
                }
            }
            Object messageObj = firstChoice.get("message");
            if (messageObj instanceof Map) {
                Map<?, ?> message = (Map<?, ?>) messageObj;
                Object content = message.get("content");
                if (content instanceof String) {
                    return (String) content;
                }
            }
        } catch (Exception ex) {
            return null;
        }
        return null;
    }

    private void sendEvent(SseEmitter emitter, String payload) throws IOException {
        emitter.send(SseEmitter.event().data(payload));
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

    private String newRequestId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
