# SUMMARY

- Groq OpenAI 호환 SSE를 POST로 호출하는 백엔드 API(/api/groq/stream)를 추가했습니다.
- 응답 스트림에서 delta.content만 추출해 브라우저로 다시 SSE로 전달합니다.
- Pinia store와 데모 화면을 추가해 브라우저에서 실시간 스트림 출력이 가능합니다.
- EntryPage 및 App 라우팅을 연결해 관리 화면에서도 데모로 이동할 수 있습니다.
