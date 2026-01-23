## Segment 1 (L1-L26)

```
package com.bomin.todo.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "auth")
public class AuthProperties {
    // [PATCH:social-login-oauth] auth configuration for social login flow
    private final Mock mock = new Mock();
    private final Provider kakao = new Provider();
    private final Provider naver = new Provider();
    private List<String> allowedRedirects = new ArrayList<>();
    private String defaultRedirect = "/";

    public Mock getMock() {
        return mock;
    }

    public Provider getKakao() {
        return kakao;
    }

```

설명: 로그인 성공/실패 후 리다이렉트를 제어하는 구간입니다.

## Segment 2 (L28-L53)

```
        return naver;
    }

    public List<String> getAllowedRedirects() {
        return allowedRedirects;
    }

    public void setAllowedRedirects(List<String> allowedRedirects) {
        this.allowedRedirects = allowedRedirects;
    }

    public String getDefaultRedirect() {
        return defaultRedirect;
    }

    public void setDefaultRedirect(String defaultRedirect) {
        this.defaultRedirect = defaultRedirect;
    }

    public static class Mock {
        private boolean enabled = false;

        public boolean isEnabled() {
            return enabled;
        }

```

설명: 로그인 성공/실패 후 리다이렉트를 제어하는 구간입니다.

## Segment 3 (L59-L71)

```
    public static class Provider {
        private String clientId = "";
        private String clientSecret = "";
        private String redirectUri = "";
        private String authUrl = "";
        private String tokenUrl = "";
        private String userInfoUrl = "";
        private String scope = "";

        public String getClientId() {
            return clientId;
        }

```

설명: 로그인 성공/실패 후 리다이렉트를 제어하는 구간입니다.

## Segment 4 (L81-L119)

```
            this.clientSecret = clientSecret;
        }

        public String getRedirectUri() {
            return redirectUri;
        }

        public void setRedirectUri(String redirectUri) {
            this.redirectUri = redirectUri;
        }

        public String getAuthUrl() {
            return authUrl;
        }

        public void setAuthUrl(String authUrl) {
            this.authUrl = authUrl;
        }

        public String getTokenUrl() {
            return tokenUrl;
        }

        public void setTokenUrl(String tokenUrl) {
            this.tokenUrl = tokenUrl;
        }

        public String getUserInfoUrl() {
            return userInfoUrl;
        }

        public void setUserInfoUrl(String userInfoUrl) {
            this.userInfoUrl = userInfoUrl;
        }

        public String getScope() {
            return scope;
        }

```

설명: 로그인 성공/실패 후 리다이렉트를 제어하는 구간입니다.
