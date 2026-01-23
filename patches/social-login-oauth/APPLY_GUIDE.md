# APPLY GUIDE

1) 파일 적용
- FILELIST.md에 나열된 파일을 patches/social-login-oauth/src/ 경로 구조 그대로 프로젝트에 복사합니다.

2) 환경변수/설정
- Real 모드 사용 시 아래 값을 환경변수로 주입하거나 application.yml에 매핑합니다.
  - KAKAO_CLIENT_ID, KAKAO_CLIENT_SECRET, KAKAO_REDIRECT_URI, KAKAO_SCOPE
  - NAVER_CLIENT_ID, NAVER_CLIENT_SECRET, NAVER_REDIRECT_URI, NAVER_SCOPE
- Redirect 허용 목록은 auth.allowed-redirects에 프론트 주소(예: http://localhost:5173)를 추가합니다.

3) Mock 모드
- local/dev 프로파일에서 auth.mock.enabled=true로 설정되어 있습니다.
- 실제 OAuth 연동이 불가능한 환경에서는 Mock 모드로 버튼 클릭 시 로그인 성공을 확인합니다.

4) 실행
- Backend: `cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=local`
- Frontend: `cd frontend && npm run dev -- --host 0.0.0.0 --port 5173`

5) 확인
- 소셜 로그인 데모: `/demo/social-login`
- Patchbook: `/patchbook` -> 해당 패치 상세 -> INTERPRETATION 탭 확인
