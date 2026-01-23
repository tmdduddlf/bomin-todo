# APPLY GUIDE

1. `backend/src/main/java/com/bomin/todo/groq/GroqStreamService.java`의 `GROQ_API_KEY` 상수를 실제 키로 교체합니다.
2. 백엔드 실행: `cd backend && ./mvnw spring-boot:run`
3. 프론트 실행: `cd frontend && npm run dev`
4. 브라우저에서 `/demo/groq-stream` 접근 후 Start 버튼을 눌러 스트리밍을 확인합니다.

주의
- API Key가 노출되면 즉시 폐기/재발급(rotate)하세요.
