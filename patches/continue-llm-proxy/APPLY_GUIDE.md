# APPLY GUIDE

## 1) 파일 적용
- FILELIST.md에 나열된 파일을 patches/continue-llm-proxy/src/ 경로 구조 그대로 프로젝트에 복사합니다.

## 2) 환경변수/설정
- 외부 LLM 연결 정보는 환경변수로 주입합니다.
  - LLM_PROXY_BASE_URL (예: https://api.example.com)
  - LLM_PROXY_CHAT_PATH (기본 /v1/chat/completions)
  - LLM_PROXY_API_KEY (Bearer 토큰)
  - LLM_PROXY_MODEL (기본 gpt-oss-120b)
- 보호 키 옵션(선택):
  - LLM_PROXY_AUTH_ENABLED=true
  - LLM_PROXY_AUTH_KEY=<your-key>

## 3) Mock 모드
- local/dev 프로파일에서는 llm.proxy.mock.enabled=true로 설정되어 있습니다.
- 실제 upstream이 없더라도 스트리밍 동작을 확인할 수 있습니다.

## 4) 실행
- Backend: `cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=local`
- Frontend: `cd frontend && npm run dev -- --host 0.0.0.0 --port 5173`

## 5) 스트리밍 확인 (curl 예시)
- Continue 전용 엔드포인트:

```bash
curl -N -H "Content-Type: application/json" \
  -H "X-API-KEY: <optional>" \
  -d '{"prompt":"hello","stream":true,"model":"gpt-oss-120b"}' \
  http://localhost:8080/api/continue/chat
```

- OpenAI 호환 엔드포인트:

```bash
curl -N -H "Content-Type: application/json" \
  -H "X-API-KEY: <optional>" \
  -d '{"model":"gpt-oss-120b","stream":true,"messages":[{"role":"user","content":"hello"}]}' \
  http://localhost:8080/v1/chat/completions
```

## 6) Continue 플러그인 설정 예시
- Base URL: `http://<server-host>:8080`
- Endpoint: `/v1/chat/completions`
- Model: `gpt-oss-120b`
- Stream: true
- (선택) X-API-KEY 헤더 추가

## 7) 데모 페이지
- `/demo/continue-proxy`
- 엔드포인트 토글 후 “스트리밍 시작” 클릭
