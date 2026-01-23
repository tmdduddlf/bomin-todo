package com.bomin.todo.llmproxy.dto;

public record LlmProxyStatus(
        String at,
        String mode,
        String upstreamBaseUrl,
        String upstreamChatPath,
        Integer lastStatusCode,
        String lastError,
        String lastEvent
) {}
