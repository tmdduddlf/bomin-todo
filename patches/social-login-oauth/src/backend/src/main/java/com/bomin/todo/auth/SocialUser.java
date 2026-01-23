package com.bomin.todo.auth;

import java.time.Instant;
import java.util.UUID;

public class SocialUser {
    // [PATCH:social-login-oauth] minimal social user model for session/auth
    private final String id;
    private final SocialProvider provider;
    private final String providerUserId;
    private String nickname;
    private String email;
    private final Instant createdAt;
    private Instant updatedAt;

    public SocialUser(SocialProvider provider, String providerUserId) {
        this.id = UUID.randomUUID().toString();
        this.provider = provider;
        this.providerUserId = providerUserId;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public String getId() {
        return id;
    }

    public SocialProvider getProvider() {
        return provider;
    }

    public String getProviderUserId() {
        return providerUserId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
        this.updatedAt = Instant.now();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.updatedAt = Instant.now();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
