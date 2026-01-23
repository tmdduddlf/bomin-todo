package com.bomin.todo.llmproxy.dto;

// Request payload for the Continue streaming demo.
public class ContinueChatRequest {
    private String prompt;
    private Boolean stream;
    private String model;

    public ContinueChatRequest() {
    }

    public ContinueChatRequest(String prompt, Boolean stream, String model) {
        this.prompt = prompt;
        this.stream = stream;
        this.model = model;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public Boolean getStream() {
        return stream;
    }

    public void setStream(Boolean stream) {
        this.stream = stream;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}
