package com.bomin.todo.auth;

import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class SocialUserRepository {
    // [PATCH:social-login-oauth] in-memory repository for social users
    private final Map<String, SocialUser> store = new ConcurrentHashMap<>();

    public SocialUser upsert(SocialProvider provider, String providerUserId, String nickname, String email) {
        String key = toKey(provider, providerUserId);
        SocialUser user = store.get(key);
        if (user == null) {
            user = new SocialUser(provider, providerUserId);
            store.put(key, user);
        }
        if (nickname != null && !nickname.isBlank()) {
            user.setNickname(nickname);
        }
        if (email != null && !email.isBlank()) {
            user.setEmail(email);
        }
        return user;
    }

    public SocialUser findByProvider(SocialProvider provider, String providerUserId) {
        return store.get(toKey(provider, providerUserId));
    }

    private String toKey(SocialProvider provider, String providerUserId) {
        return provider.name() + ":" + providerUserId;
    }
}
