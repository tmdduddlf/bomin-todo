## Segment 1 (L1-L25)

```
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
```

설명: 세션에 로그인 상태를 저장하거나 해제하는 구간입니다.

## Segment 2 (L29-L39)

```
        return provider;
    }

    public String getProviderUserId() {
        return providerUserId;
    }

    public String getNickname() {
        return nickname;
    }

```

설명: 핵심 흐름을 구성하는 로직입니다.
