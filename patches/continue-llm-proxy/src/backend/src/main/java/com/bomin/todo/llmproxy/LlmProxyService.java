package com.bomin.todo.llmproxy;

import com.bomin.todo.llmproxy.dto.ChatCompletionRequest;
import com.bomin.todo.llmproxy.dto.ChatMessage;
import com.bomin.todo.llmproxy.dto.ContinueChatRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LlmProxyService {
    // [PATCH:continue-llm-proxy] relay streaming responses from upstream LLM
    private static final String DONE_SIGNAL = "[DONE]";

    private final LlmProxyProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public LlmProxyService(LlmProxyProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(properties.getTimeout().getConnectMs()))
                .build();
    }

    public void streamOpenAi(ChatCompletionRequest request, SseEmitter emitter) {
        ChatCompletionRequest payload = normalizeChatRequest(request);
        streamUpstream(payload, emitter, true);
    }

    public void streamContinue(ContinueChatRequest request, SseEmitter emitter) {
        ChatCompletionRequest payload = normalizeContinueRequest(request);
        streamUpstream(payload, emitter, false);
    }

    private ChatCompletionRequest normalizeChatRequest(ChatCompletionRequest request) {
        String model = request.getModel();
        if (model == null || model.isBlank()) {
            model = properties.getUpstream().getModel();
        }
        Boolean stream = request.getStream();
        if (stream == null) {
            stream = true;
        }
        List<ChatMessage> messages = request.getMessages();
        if (messages == null) {
            messages = new ArrayList<>();
            messages.add(new ChatMessage("user", ""));
        }
        return new ChatCompletionRequest(model, messages, stream, request.getTemperature());
    }

    private ChatCompletionRequest normalizeContinueRequest(ContinueChatRequest request) {
        String prompt = request.getPrompt() == null ? "" : request.getPrompt();
        String model = request.getModel();
        if (model == null || model.isBlank()) {
            model = properties.getUpstream().getModel();
        }
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("user", prompt));
        Boolean stream = request.getStream();
        if (stream == null) {
            stream = true;
        }
        return new ChatCompletionRequest(model, messages, stream, null);
    }

    private void streamUpstream(ChatCompletionRequest payload, SseEmitter emitter, boolean openAiMode) {
        if (properties.getMock().isEnabled()) {
            streamMock(emitter, openAiMode);
            return;
        }

        String baseUrl = properties.getUpstream().getBaseUrl();
        if (baseUrl == null || baseUrl.isBlank()) {
            streamMockOrError(emitter, "upstream baseUrl missing", openAiMode);
            return;
        }

        HttpRequest request = buildRequest(payload);
        try {
            HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() >= 400) {
                streamMockOrError(emitter, "upstream error", openAiMode);
                return;
            }
            relayStream(response.body(), emitter);
        } catch (Exception ex) {
            streamMockOrError(emitter, "upstream request failed", openAiMode);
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

    private void relayStream(InputStream inputStream, SseEmitter emitter) {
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
                sendEvent(emitter, payload);
            }
            if (!doneSent) {
                sendEvent(emitter, DONE_SIGNAL);
            }
            emitter.complete();
        } catch (Exception ex) {
            emitter.completeWithError(ex);
        }
    }

    private void streamMockOrError(SseEmitter emitter, String message, boolean openAiMode) {
        if (properties.getMock().isEnabled()) {
            streamMock(emitter, openAiMode);
            return;
        }
        try {
            Map<String, Object> errorPayload = new HashMap<>();
            errorPayload.put("error", message);
            sendEvent(emitter, objectMapper.writeValueAsString(errorPayload));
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

    private void sendEvent(SseEmitter emitter, String payload) throws IOException {
        emitter.send(SseEmitter.event().data(payload));
    }
}
