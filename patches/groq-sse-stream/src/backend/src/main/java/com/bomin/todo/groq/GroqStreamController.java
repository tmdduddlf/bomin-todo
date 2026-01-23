package com.bomin.todo.groq;

import com.bomin.todo.groq.dto.GroqStreamReq;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/groq")
public class GroqStreamController {
    private final GroqStreamService service;

    public GroqStreamController(GroqStreamService service) {
        this.service = service;
    }

    @PostMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestBody GroqStreamReq request) {
        return service.stream(request);
    }
}
