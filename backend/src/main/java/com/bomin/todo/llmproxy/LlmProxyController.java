package com.bomin.todo.llmproxy;

import com.bomin.todo.llmproxy.dto.ChatCompletionRequest;
import com.bomin.todo.llmproxy.dto.ContinueChatRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.bomin.todo.llmproxy.dto.LlmProxyStatus;

@RestController
public class LlmProxyController {
    // [PATCH:continue-llm-proxy] controller for Continue/OpenAI-compatible streaming
    private final LlmProxyService service;
    private final LlmProxyProperties properties;

    public LlmProxyController(LlmProxyService service, LlmProxyProperties properties) {
        this.service = service;
        this.properties = properties;
    }

    @PostMapping(path = "/v1/chat/completions", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<SseEmitter> openAiStream(
            @RequestBody ChatCompletionRequest request,
            HttpServletRequest httpRequest
    ) {
        if (!isAuthorized(httpRequest)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        // Run streaming on a background thread to keep the response open.
        final SseEmitter emitter = new SseEmitter(0L);
        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                service.streamOpenAi(request, emitter);
            }
        });
        worker.setDaemon(true);
        worker.start();
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-cache")
                .contentType(MediaType.TEXT_EVENT_STREAM)
                .body(emitter);
    }

    @PostMapping(path = "/api/continue/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<SseEmitter> continueStream(
            @RequestBody ContinueChatRequest request,
            HttpServletRequest httpRequest
    ) {
        if (!isAuthorized(httpRequest)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        // Run streaming on a background thread to keep the response open.
        final SseEmitter emitter = new SseEmitter(0L);
        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                service.streamContinue(request, emitter);
            }
        });
        worker.setDaemon(true);
        worker.start();
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-cache")
                .contentType(MediaType.TEXT_EVENT_STREAM)
                .body(emitter);
    }

    @GetMapping(path = "/api/continue/status")
    public ResponseEntity<LlmProxyStatus> continueStatus(HttpServletRequest httpRequest) {
        if (!isAuthorized(httpRequest)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(service.getLastStatus());
    }

    private boolean isAuthorized(HttpServletRequest request) {
        if (!properties.getAuth().isEnabled()) {
            return true;
        }
        String expected = properties.getAuth().getApiKey();
        if (expected == null || expected.isBlank()) {
            return false;
        }
        String actual = request.getHeader("X-API-KEY");
        return expected.equals(actual);
    }
}
