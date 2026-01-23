# SUMMARY

- Continue 플러그인용 LLM 프록시를 신규 컨트롤러/서비스로 분리해 SSE 스트리밍을 그대로 릴레이하도록 구현했습니다.
- OpenAI 호환 엔드포인트(/v1/chat/completions)와 Continue 전용 엔드포인트(/api/continue/chat)를 동시에 제공합니다.
- 외부 LLM 호출은 java.net.http.HttpClient로 수행하며, 라인 단위로 SSE 데이터를 즉시 전송합니다.
- 외부 설정 누락/오류 시 mock 스트리밍으로 fallback 할 수 있게 했습니다.
- 데모 페이지(/demo/continue-proxy)에서 프롬프트 입력 후 스트리밍 응답을 실시간 확인합니다.

안전장치
- upstream/baseUrl 누락 또는 실패 시 mock 모드가 켜져 있으면 가짜 토큰을 스트리밍합니다.
- API Key 보호 옵션(X-API-KEY)은 기본 off이며, 설정 시에만 강제됩니다.
- 토큰/키는 로그에 출력하지 않습니다.
