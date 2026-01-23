package com.bomin.todo.auth;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class SocialAuthController {
    // [PATCH:social-login-oauth] social login endpoints with mock fallback
    private final SocialAuthService authService;
    private final AuthProperties properties;

    public SocialAuthController(SocialAuthService authService, AuthProperties properties) {
        this.authService = authService;
        this.properties = properties;
    }

    @GetMapping("/{provider}/login")
    public ResponseEntity<Void> login(
            @PathVariable String provider,
            @RequestParam(name = "redirect", required = false) String redirect,
            HttpSession session
    ) {
        try {
            SocialProvider resolved = SocialProvider.from(provider);
            String next = authService.startLogin(resolved, redirect, session);
            return ResponseEntity.status(302)
                    .header(HttpHeaders.LOCATION, next)
                    .build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        } catch (AuthException ex) {
            String fallback = authService.sanitizeRedirect(redirect)
                    .orElse(properties.getDefaultRedirect());
            return ResponseEntity.status(302)
                    .header(HttpHeaders.LOCATION, appendQuery(fallback, "login", "failed", "reason", ex.getMessage()))
                    .build();
        }
    }

    @GetMapping("/{provider}/callback")
    public ResponseEntity<Void> callback(
            @PathVariable String provider,
            @RequestParam(name = "code", required = false) String code,
            @RequestParam(name = "state", required = false) String state,
            @RequestParam(name = "error", required = false) String error,
            HttpSession session
    ) {
        SocialProvider resolved;
        try {
            resolved = SocialProvider.from(provider);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
        String redirect = authService.consumeRedirect(resolved, session)
                .orElse(properties.getDefaultRedirect());

        if (error != null && !error.isBlank()) {
            return ResponseEntity.status(302)
                    .header(HttpHeaders.LOCATION, appendQuery(redirect, "login", "failed", "reason", error))
                    .build();
        }

        if (code == null || code.isBlank() || state == null || state.isBlank()) {
            return ResponseEntity.status(302)
                    .header(HttpHeaders.LOCATION, appendQuery(redirect, "login", "failed", "reason", "invalid_callback"))
                    .build();
        }

        try {
            authService.handleCallback(resolved, code, state, session);
            return ResponseEntity.status(302)
                    .header(HttpHeaders.LOCATION, appendQuery(redirect, "login", "success", "provider", resolved.name()))
                    .build();
        } catch (AuthException ex) {
            return ResponseEntity.status(302)
                    .header(HttpHeaders.LOCATION, appendQuery(redirect, "login", "failed", "reason", ex.getMessage()))
                    .build();
        }
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpSession session) {
        Optional<SocialUser> user = authService.getSessionUser(session);
        if (user.isEmpty()) {
            return Map.of("loggedIn", false);
        }
        SocialUser value = user.get();
        String nickname = value.getNickname() == null ? "" : value.getNickname();
        String email = value.getEmail() == null ? "" : value.getEmail();
        return Map.of(
                "loggedIn", true,
                "user", Map.of(
                        "id", value.getId(),
                        "provider", value.getProvider().name(),
                        "providerUserId", value.getProviderUserId(),
                        "nickname", nickname,
                        "email", email,
                        "updatedAt", value.getUpdatedAt().toString()
                )
        );
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        authService.clearSession(session);
        return Map.of("loggedIn", false);
    }

    private String appendQuery(String base, String key, String value, String key2, String value2) {
        return UriComponentsBuilder.fromUriString(base)
                .queryParam(key, value)
                .queryParam(key2, value2)
                .build(true)
                .toUriString();
    }
}
