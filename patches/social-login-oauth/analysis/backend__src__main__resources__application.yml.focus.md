## Segment 1 (L5-L14)

```
  datasource:
    url: jdbc:h2:file:./data/todo;MODE=Oracle
    driver-class-name: org.h2.Driver
    username: sa
    password:
  h2:
    console:
      enabled: true
      path: /h2-console
  sql:
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 2 (L20-L50)

```
  configuration:
    map-underscore-to-camel-case: true

patchbook:
  # [PATCH:insurance-premium-period-sheet] patchbook defaults (disabled)
  enabled: false
  root: ./patches

auth:
  # [PATCH:social-login-oauth] social login defaults (disabled)
  mock:
    enabled: false
  allowed-redirects: []
  default-redirect: /
  kakao:
    client-id: ${KAKAO_CLIENT_ID:}
    client-secret: ${KAKAO_CLIENT_SECRET:}
    redirect-uri: ${KAKAO_REDIRECT_URI:}
    auth-url: https://kauth.kakao.com/oauth/authorize
    token-url: https://kauth.kakao.com/oauth/token
    user-info-url: https://kapi.kakao.com/v2/user/me
    scope: ${KAKAO_SCOPE:}
  naver:
    client-id: ${NAVER_CLIENT_ID:}
    client-secret: ${NAVER_CLIENT_SECRET:}
    redirect-uri: ${NAVER_REDIRECT_URI:}
    auth-url: https://nid.naver.com/oauth2.0/authorize
    token-url: https://nid.naver.com/oauth2.0/token
    user-info-url: https://openapi.naver.com/v1/nid/me
    scope: ${NAVER_SCOPE:}

```

설명: 로그인 성공/실패 후 리다이렉트를 제어하는 구간입니다.
