L1: code: server:
L2: code: port: 8080
L3: blank line
L4: code: spring:
L5: code: datasource:
L6: code: url: jdbc:h2:file:./data/todo;MODE=Oracle
L7: code: driver-class-name: org.h2.Driver
L8: code: username: sa
L9: code: password:
L10: code: h2:
L11: code: console:
L12: code: enabled: true
L13: code: path: /h2-console
L14: code: sql:
L15: code: init:
L16: code: mode: always
L17: blank line
L18: code: mybatis:
L19: code: mapper-locations: classpath:mapper/*.xml
L20: code: configuration:
L21: code: map-underscore-to-camel-case: true
L22: blank line
L23: code: patchbook:
L24: code: # [PATCH:insurance-premium-period-sheet] patchbook defaults (disabled)
L25: code: enabled: false
L26: code: root: ./patches
L27: blank line
L28: code: auth:
L29: code: # [PATCH:social-login-oauth] social login defaults (disabled)
L30: code: mock:
L31: code: enabled: false
L32: code: allowed-redirects: []
L33: code: default-redirect: /
L34: code: kakao:
L35: code: client-id: ${KAKAO_CLIENT_ID:}
L36: code: client-secret: ${KAKAO_CLIENT_SECRET:}
L37: code: redirect-uri: ${KAKAO_REDIRECT_URI:}
L38: code: auth-url: https://kauth.kakao.com/oauth/authorize
L39: code: token-url: https://kauth.kakao.com/oauth/token
L40: code: user-info-url: https://kapi.kakao.com/v2/user/me
L41: code: scope: ${KAKAO_SCOPE:}
L42: code: naver:
L43: code: client-id: ${NAVER_CLIENT_ID:}
L44: code: client-secret: ${NAVER_CLIENT_SECRET:}
L45: code: redirect-uri: ${NAVER_REDIRECT_URI:}
L46: code: auth-url: https://nid.naver.com/oauth2.0/authorize
L47: code: token-url: https://nid.naver.com/oauth2.0/token
L48: code: user-info-url: https://openapi.naver.com/v1/nid/me
L49: code: scope: ${NAVER_SCOPE:}
L50: blank line
L51: code: llm:
L52: code: proxy:
L53: code: # [PATCH:continue-llm-proxy] upstream proxy defaults
L54: code: upstream:
L55: code: base-url: ${LLM_PROXY_BASE_URL:}
L56: code: chat-path: ${LLM_PROXY_CHAT_PATH:/v1/chat/completions}
L57: code: api-key: ${LLM_PROXY_API_KEY:}
L58: code: model: ${LLM_PROXY_MODEL:gpt-oss-120b}
L59: code: auth:
L60: code: enabled: ${LLM_PROXY_AUTH_ENABLED:false}
L61: code: api-key: ${LLM_PROXY_AUTH_KEY:}
L62: code: mock:
L63: code: enabled: false
L64: code: token-interval-ms: 120
L65: code: timeout:
L66: code: connect-ms: 5000
L67: code: read-ms: 30000
L68: blank line