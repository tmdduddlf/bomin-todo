# SUMMARY

- 카카오/네이버 OAuth 로그인 흐름을 위한 백엔드 엔드포인트와 세션 기반 로그인 상태(/api/auth/me, /api/auth/logout)를 추가했습니다.
- Mock 모드(auth.mock.enabled)에서는 실제 외부 OAuth 호출 없이 가짜 로그인 성공을 시뮬레이션합니다.
- 새 소셜 로그인 데모 페이지(/demo/social-login)를 만들어 로그인 버튼/상태/로그아웃 UI를 제공합니다.
- Patchbook 상세에 INTERPRETATION 탭을 추가하고, patches/<slug>/analysis 결과물을 읽어 복붙 가능한 형태로 노출합니다.
- Patchbook API는 analysis 파일 목록/내용을 함께 내려줍니다.

안전장치
- OAuth state 검증 및 redirect allowlist 검증을 적용했습니다.
- OAuth 설정값 미존재 시 로그인은 실패로 처리되고 기존 서비스 흐름에는 영향이 없습니다.
- Mock 모드/Real 모드 전환은 프로파일/환경변수로 제어합니다.
