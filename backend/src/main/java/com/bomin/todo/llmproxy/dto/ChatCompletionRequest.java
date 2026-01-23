package com.bomin.todo.llmproxy.dto;

import java.util.List;

// Request payload for OpenAI-compatible chat completions.
public class ChatCompletionRequest {
    private String model;
    private List<ChatMessage> messages;
    private Boolean stream;
    private Double temperature;

    public ChatCompletionRequest() {
    }

    public ChatCompletionRequest(String model, List<ChatMessage> messages, Boolean stream, Double temperature) {
        this.model = model;
        this.messages = messages;
        this.stream = stream;
        this.temperature = temperature;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<ChatMessage> messages) {
        this.messages = messages;
    }

    public Boolean getStream() {
        return stream;
    }

    public void setStream(Boolean stream) {
        this.stream = stream;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }
}
