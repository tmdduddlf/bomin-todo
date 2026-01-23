## Segment 1 (L1-L20)

```
patchbook:
  # [PATCH:insurance-premium-period-sheet] enable patchbook for local profile
  enabled: true
  root: ../patches

auth:
  # [PATCH:social-login-oauth] enable mock social login for local profile
  mock:
    enabled: true
  allowed-redirects:
    - http://localhost:5173
    - http://127.0.0.1:5173
    - http://100.77.57.7:5173

llm:
  proxy:
    # [PATCH:continue-llm-proxy] enable mock streaming for local profile
    mock:
      enabled: true

```

설명: 로그인 성공/실패 후 리다이렉트를 제어하는 구간입니다.
