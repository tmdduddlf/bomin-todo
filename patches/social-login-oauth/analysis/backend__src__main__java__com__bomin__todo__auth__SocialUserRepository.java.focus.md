## Segment 1 (L1-L34)

```
package com.bomin.todo.auth;

import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class SocialUserRepository {
    // [PATCH:social-login-oauth] in-memory repository for social users
    private final Map<String, SocialUser> store = new ConcurrentHashMap<>();

    public SocialUser upsert(SocialProvider provider, String providerUserId, String nickname, String email) {
        String key = toKey(provider, providerUserId);
        SocialUser user = store.computeIfAbsent(key, k -> new SocialUser(provider, providerUserId));
        if (nickname != null && !nickname.isBlank()) {
            user.setNickname(nickname);
        }
        if (email != null && !email.isBlank()) {
            user.setEmail(email);
        }
        return user;
    }

    public Optional<SocialUser> findByProvider(SocialProvider provider, String providerUserId) {
        return Optional.ofNullable(store.get(toKey(provider, providerUserId)));
    }

    private String toKey(SocialProvider provider, String providerUserId) {
        return provider.name() + ":" + providerUserId;
    }
}

```

설명: 핵심 흐름을 구성하는 로직입니다.
