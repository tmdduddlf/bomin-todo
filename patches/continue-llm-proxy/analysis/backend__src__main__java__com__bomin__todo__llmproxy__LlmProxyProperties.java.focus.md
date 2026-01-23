## Segment 1 (L8-L30)

```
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

```

설명: Mock 모드에서 가짜 로그인 흐름을 만드는 구간입니다.

## Segment 2 (L67-L76)

```
        }
    }

    public static class Auth {
        private boolean enabled = false;
        private String apiKey = "";

        public boolean isEnabled() {
            return enabled;
        }
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 3 (L88-L114)

```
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
```

설명: Mock 모드에서 가짜 로그인 흐름을 만드는 구간입니다.
