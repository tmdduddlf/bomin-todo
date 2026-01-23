package com.bomin.todo.llmproxy;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "llm.proxy")
public class LlmProxyProperties {
    // [PATCH:continue-llm-proxy] configuration for LLM proxy streaming
    private final Upstream upstream = new Upstream();
    private final Auth auth = new Auth();
    private final Mock mock = new Mock();
    private final Timeout timeout = new Timeout();

    public Upstream getUpstream() {
        return upstream;
    }

    public Auth getAuth() {
        return auth;
    }

    public Mock getMock() {
        return mock;
    }

    public Timeout getTimeout() {
        return timeout;
    }

    public static class Upstream {
        private String baseUrl = "";
        private String chatPath = "/v1/chat/completions";
        private String apiKey = "";
        private String model = "gpt-oss-120b";

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getChatPath() {
            return chatPath;
        }

        public void setChatPath(String chatPath) {
            this.chatPath = chatPath;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }
    }

    public static class Auth {
        private boolean enabled = false;
        private String apiKey = "";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }
    }

    public static class Mock {
        private boolean enabled = false;
        private long tokenIntervalMs = 120;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public long getTokenIntervalMs() {
            return tokenIntervalMs;
        }

        public void setTokenIntervalMs(long tokenIntervalMs) {
            this.tokenIntervalMs = tokenIntervalMs;
        }
    }

    public static class Timeout {
        private long connectMs = 5000;
        private long readMs = 30000;

        public long getConnectMs() {
            return connectMs;
        }

        public void setConnectMs(long connectMs) {
            this.connectMs = connectMs;
        }

        public long getReadMs() {
            return readMs;
        }

        public void setReadMs(long readMs) {
            this.readMs = readMs;
        }
    }
}
