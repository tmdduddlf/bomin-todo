package com.bomin.todo.auth;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class SocialAuthService {
    // [PATCH:social-login-oauth] auth service for social login and mock flow
    private static final String SESSION_USER_KEY = "AUTH_USER";
    private static final String STATE_PREFIX = "OAUTH_STATE_";
    private static final String REDIRECT_PREFIX = "OAUTH_REDIRECT_";

    private final AuthProperties properties;
    private final SocialUserRepository repository;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    public SocialAuthService(
            AuthProperties properties,
            SocialUserRepository repository,
            ObjectMapper objectMapper,
            RestTemplateBuilder restTemplateBuilder
    ) {
        this.properties = properties;
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(5))
                .setReadTimeout(Duration.ofSeconds(5))
                .build();
    }

    public String startLogin(SocialProvider provider, String redirect, HttpSession session) {
        String safeRedirect = sanitizeRedirect(redirect);
        if (safeRedirect == null || safeRedirect.isBlank()) {
            safeRedirect = properties.getDefaultRedirect();
        }
        if (properties.getMock().isEnabled()) {
            SocialUser user = mockUser(provider);
            session.setAttribute(SESSION_USER_KEY, user);
            return appendQuery(safeRedirect, "login", "success", "provider", provider.name(), "mode", "mock");
        }

        AuthProperties.Provider config = getProviderConfig(provider);
        validateProvider(config);

        String state = UUID.randomUUID().toString();
        session.setAttribute(stateKey(provider), state);
        session.setAttribute(redirectKey(provider), safeRedirect);

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(config.getAuthUrl())
                .queryParam("response_type", "code")
                .queryParam("client_id", config.getClientId())
                .queryParam("redirect_uri", config.getRedirectUri())
                .queryParam("state", state);

        if (!config.getScope().isBlank()) {
            builder.queryParam("scope", config.getScope());
        }

        return builder.build(true).toUriString();
    }

    public SocialUser handleCallback(
            SocialProvider provider,
            String code,
            String state,
            HttpSession session
    ) {
        Object stateValue = session.getAttribute(stateKey(provider));
        String storedState = stateValue == null ? "" : stateValue.toString();
        if (storedState.isBlank() || !storedState.equals(state)) {
            throw new AuthException("state 검증 실패");
        }

        AuthProperties.Provider config = getProviderConfig(provider);
        validateProvider(config);

        String accessToken = exchangeToken(provider, config, code, state);
        OAuthProfile profile = fetchProfile(provider, config, accessToken);
        SocialUser user = repository.upsert(provider, profile.getProviderUserId(), profile.getNickname(), profile.getEmail());
        session.setAttribute(SESSION_USER_KEY, user);
        session.removeAttribute(stateKey(provider));
        return user;
    }

    public SocialUser getSessionUser(HttpSession session) {
        Object value = session.getAttribute(SESSION_USER_KEY);
        if (value instanceof SocialUser) {
            return (SocialUser) value;
        }
        return null;
    }

    public void clearSession(HttpSession session) {
        session.invalidate();
    }

    public String consumeRedirect(SocialProvider provider, HttpSession session) {
        Object value = session.getAttribute(redirectKey(provider));
        session.removeAttribute(redirectKey(provider));
        if (value == null) {
            return null;
        }
        return value.toString();
    }

    public String sanitizeRedirect(String redirect) {
        if (redirect == null || redirect.isBlank()) {
            return null;
        }
        if (redirect.startsWith("/")) {
            return redirect;
        }
        List<String> allowed = properties.getAllowedRedirects();
        if (allowed != null) {
            for (String entry : allowed) {
                if (!entry.isBlank() && redirect.startsWith(entry)) {
                    return redirect;
                }
            }
        }
        return null;
    }

    private SocialUser mockUser(SocialProvider provider) {
        String providerUserId = "mock-" + provider.name().toLowerCase() + "-user";
        String nickname = provider == SocialProvider.KAKAO ? "카카오 목 사용자" : "네이버 목 사용자";
        String email = provider == SocialProvider.KAKAO ? "mock-kakao@example.com" : "mock-naver@example.com";
        return repository.upsert(provider, providerUserId, nickname, email);
    }

    private AuthProperties.Provider getProviderConfig(SocialProvider provider) {
        return provider == SocialProvider.KAKAO ? properties.getKakao() : properties.getNaver();
    }

    private void validateProvider(AuthProperties.Provider provider) {
        if (provider.getClientId().isBlank()
                || provider.getClientSecret().isBlank()
                || provider.getRedirectUri().isBlank()
                || provider.getAuthUrl().isBlank()
                || provider.getTokenUrl().isBlank()
                || provider.getUserInfoUrl().isBlank()) {
            throw new AuthException("OAuth 설정이 누락되었습니다");
        }
    }

    private String exchangeToken(SocialProvider provider, AuthProperties.Provider config, String code, String state) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("client_id", config.getClientId());
        form.add("client_secret", config.getClientSecret());
        form.add("redirect_uri", config.getRedirectUri());
        form.add("code", code);
        if (provider == SocialProvider.NAVER) {
            form.add("state", state);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(form, headers);
        String response = restTemplate.postForObject(config.getTokenUrl(), request, String.class);
        Map<String, Object> payload = parseJsonMap(response);
        Object token = payload.get("access_token");
        if (token == null) {
            throw new AuthException("토큰 응답에 access_token이 없습니다");
        }
        return token.toString();
    }

    private OAuthProfile fetchProfile(SocialProvider provider, AuthProperties.Provider config, String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        HttpEntity<Void> request = new HttpEntity<>(headers);
        String response = restTemplate.exchange(
                config.getUserInfoUrl(),
                org.springframework.http.HttpMethod.GET,
                request,
                String.class
        ).getBody();
        Map<String, Object> payload = parseJsonMap(response);

        if (provider == SocialProvider.KAKAO) {
            Object id = payload.get("id");
            Map<String, Object> account = asMap(payload.get("kakao_account"));
            Map<String, Object> properties = asMap(payload.get("properties"));
            String nickname = asString(properties.get("nickname"));
            String email = asString(account.get("email"));
            if (id == null) {
                throw new AuthException("카카오 사용자 id를 찾을 수 없습니다");
            }
            return new OAuthProfile(id.toString(), nickname, email);
        }

        Map<String, Object> responseMap = asMap(payload.get("response"));
        Object id = responseMap.get("id");
        String nickname = asString(responseMap.get("nickname"));
        String email = asString(responseMap.get("email"));
        if (id == null) {
            throw new AuthException("네이버 사용자 id를 찾을 수 없습니다");
        }
        return new OAuthProfile(id.toString(), nickname, email);
    }

    private Map<String, Object> parseJsonMap(String body) {
        if (body == null || body.isBlank()) {
            throw new AuthException("OAuth 응답이 비어 있습니다");
        }
        try {
            return objectMapper.readValue(body, new TypeReference<Map<String, Object>>() {});
        } catch (Exception ex) {
            throw new AuthException("OAuth 응답 파싱 실패");
        }
    }

    private Map<String, Object> asMap(Object value) {
        if (value instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<String, Object> cast = (Map<String, Object>) value;
            return cast;
        }
        return Collections.emptyMap();
    }

    private String asString(Object value) {
        return value == null ? "" : value.toString();
    }

    private String stateKey(SocialProvider provider) {
        return STATE_PREFIX + provider.name();
    }

    private String redirectKey(SocialProvider provider) {
        return REDIRECT_PREFIX + provider.name();
    }

    private String appendQuery(String base, String... pairs) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(base);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            builder.queryParam(pairs[i], pairs[i + 1]);
        }
        URI uri = builder.build(true).toUri();
        return uri.toString();
    }

    private static class OAuthProfile {
        private final String providerUserId;
        private final String nickname;
        private final String email;

        private OAuthProfile(String providerUserId, String nickname, String email) {
            this.providerUserId = providerUserId;
            this.nickname = nickname;
            this.email = email;
        }

        public String getProviderUserId() {
            return providerUserId;
        }

        public String getNickname() {
            return nickname;
        }

        public String getEmail() {
            return email;
        }
    }
}
