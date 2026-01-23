package com.bomin.todo.llmproxy.dto;

// Status snapshot for the streaming proxy.
public class LlmProxyStatus {
    private String at;
    private String mode;
    private String upstreamBaseUrl;
    private String upstreamChatPath;
    private Integer lastStatusCode;
    private String lastError;
    private String lastEvent;

    public LlmProxyStatus() {
    }

    public LlmProxyStatus(
            String at,
            String mode,
            String upstreamBaseUrl,
            String upstreamChatPath,
            Integer lastStatusCode,
            String lastError,
            String lastEvent
    ) {
        this.at = at;
        this.mode = mode;
        this.upstreamBaseUrl = upstreamBaseUrl;
        this.upstreamChatPath = upstreamChatPath;
        this.lastStatusCode = lastStatusCode;
        this.lastError = lastError;
        this.lastEvent = lastEvent;
    }

    public String getAt() {
        return at;
    }

    public void setAt(String at) {
        this.at = at;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getUpstreamBaseUrl() {
        return upstreamBaseUrl;
    }

    public void setUpstreamBaseUrl(String upstreamBaseUrl) {
        this.upstreamBaseUrl = upstreamBaseUrl;
    }

    public String getUpstreamChatPath() {
        return upstreamChatPath;
    }

    public void setUpstreamChatPath(String upstreamChatPath) {
        this.upstreamChatPath = upstreamChatPath;
    }

    public Integer getLastStatusCode() {
        return lastStatusCode;
    }

    public void setLastStatusCode(Integer lastStatusCode) {
        this.lastStatusCode = lastStatusCode;
    }

    public String getLastError() {
        return lastError;
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
    }

    public String getLastEvent() {
        return lastEvent;
    }

    public void setLastEvent(String lastEvent) {
        this.lastEvent = lastEvent;
    }
}
