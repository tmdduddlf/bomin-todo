package com.bomin.todo.groq;

import com.bomin.todo.groq.dto.GroqStreamReq;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class GroqStreamService {
    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String GROQ_API_KEY = "PUT_YOUR_GROQ_API_KEY_HERE";
    private static final String MODEL = "llama-3.1-8b-instant";
    private static final double DEFAULT_TEMPERATURE = 0.2d;
    private static final int DEFAULT_MAX_TOKENS = 80;

    private final ObjectMapper om;
    private final HttpClient client = HttpClient.newHttpClient();

    public GroqStreamService(ObjectMapper om) {
        this.om = om;
    }

    public SseEmitter stream(GroqStreamReq req) {
        SseEmitter emitter = new SseEmitter(0L);
        new Thread(() -> {
            try {
                pipeUpstream(req, emitter);
            } catch (Exception e) {
                try {
                    emitter.send(SseEmitter.event().name("error").data("upstream_error: " + e.getMessage()));
                } catch (Exception ignore) {
                }
                emitter.completeWithError(e);
            }
        }).start();
        return emitter;
    }

    private void pipeUpstream(GroqStreamReq req, SseEmitter emitter) throws Exception {
        double temperature = req != null && req.getTemperature() != null ? req.getTemperature() : DEFAULT_TEMPERATURE;
        int maxTokens = req != null && req.getMaxTokens() != null ? req.getMaxTokens() : DEFAULT_MAX_TOKENS;
        String prompt = req == null || req.getPrompt() == null ? "" : req.getPrompt();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", MODEL);
        body.put("stream", true);
        body.put("temperature", temperature);
        body.put("max_tokens", maxTokens);
        body.put("messages", new Object[] { Map.of("role", "user", "content", prompt) });

        String json = om.writeValueAsString(body);

        HttpRequest httpReq = HttpRequest.newBuilder()
                .uri(URI.create(GROQ_URL))
                .header("Authorization", "Bearer " + GROQ_API_KEY)
                .header("Content-Type", "application/json")
                .header("Accept", "text/event-stream")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<InputStream> resp = client.send(httpReq, HttpResponse.BodyHandlers.ofInputStream());
        if (resp.statusCode() / 100 != 2) {
            String err = new String(resp.body().readAllBytes(), StandardCharsets.UTF_8);
            throw new IllegalStateException("Groq HTTP " + resp.statusCode() + " / " + err);
        }

        relayStream(resp.body(), emitter);
    }

    private void relayStream(InputStream inputStream, SseEmitter emitter) throws Exception {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                if (!line.startsWith("data:")) continue;

                String payload = line.substring(5).trim();
                if ("[DONE]".equals(payload)) {
                    emitter.send(SseEmitter.event().name("done").data("[DONE]"));
                    emitter.complete();
                    return;
                }

                String delta = extractDeltaContent(payload);
                if (delta != null && !delta.isEmpty()) {
                    emitter.send(SseEmitter.event().data(delta, MediaType.TEXT_PLAIN));
                }
            }
        }
        emitter.complete();
    }

    private String extractDeltaContent(String jsonLine) {
        try {
            JsonNode root = om.readTree(jsonLine);
            JsonNode content = root.path("choices").path(0).path("delta").path("content");
            if (content.isMissingNode() || content.isNull()) return null;
            return content.asText();
        } catch (Exception ignore) {
            return null;
        }
    }
}
