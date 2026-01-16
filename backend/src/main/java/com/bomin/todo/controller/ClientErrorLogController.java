package com.bomin.todo.controller;

import com.bomin.todo.dto.ClientErrorLogRequest;
import com.bomin.todo.model.ClientErrorLog;
import com.bomin.todo.service.ClientErrorLogService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/client-errors")
@CrossOrigin
public class ClientErrorLogController {
    private final ClientErrorLogService logService;

    public ClientErrorLogController(ClientErrorLogService logService) {
        this.logService = logService;
    }

    @PostMapping
    public void record(@Valid @RequestBody ClientErrorLogRequest request) {
        logService.record(request);
    }

    @GetMapping
    public List<ClientErrorLog> recent(@RequestParam(value = "limit", defaultValue = "100") int limit) {
        return logService.getRecent(limit);
    }
}
