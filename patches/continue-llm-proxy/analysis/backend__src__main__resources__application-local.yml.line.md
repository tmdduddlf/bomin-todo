L1: code: patchbook:
L2: code: # [PATCH:insurance-premium-period-sheet] enable patchbook for local profile
L3: code: enabled: true
L4: code: root: ../patches
L5: blank line
L6: code: auth:
L7: code: # [PATCH:social-login-oauth] enable mock social login for local profile
L8: code: mock:
L9: code: enabled: true
L10: code: allowed-redirects:
L11: code: - http://localhost:5173
L12: code: - http://127.0.0.1:5173
L13: code: - http://100.77.57.7:5173
L14: blank line
L15: code: llm:
L16: code: proxy:
L17: code: # [PATCH:continue-llm-proxy] enable mock streaming for local profile
L18: code: mock:
L19: code: enabled: true
L20: blank line