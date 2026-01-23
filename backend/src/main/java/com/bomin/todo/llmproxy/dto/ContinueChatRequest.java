package com.bomin.todo.llmproxy.dto;

public record ContinueChatRequest(
        String prompt,
        Boolean stream,
        String model
) {}
