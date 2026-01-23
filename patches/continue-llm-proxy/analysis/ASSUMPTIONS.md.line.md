L1: code: # ASSUMPTIONS
L2: code: - 기존 화면의 계산 결과는 리팩토링 후에도 동일해야 한다.
L3: code: - 주문 계산은 내부 도메인 서비스에서 수행하고, 외부에는 DTO만 노출한다.
L4: code: - 금액/가격/비율 입력은 기본적으로 소수 둘째 자리까지 허용한다.
L5: code: - 비율 합계 허용 오차는 0.001로 본다.
L6: code: - 프론트는 Pinia store를 단일 진실 원천으로 사용한다.
L7: code: - 기존 백엔드 자동매수 기능과는 분리된 계산 로직으로 처리한다.
L8: code: - API는 추가하지 않고 내부 서비스/DTO 구조만 정리한다.
L9: code: - 통화 단위는 달러 기준으로 가정한다.
L10: code: - 비율 입력은 소수(0.5/0.5)로 유지한다.
L11: code: - 익절 매도 수량 기본값은 계산 합계다.
L12: code: - 소수점 허용 옵션은 계속 노출한다.
L13: code: - 소셜 로그인은 HttpSession 기반으로 로그인 상태를 유지한다.
L14: code: - 소셜 로그인 사용자 저장은 서버 메모리(Map) 기반으로 처리한다.
L15: code: - 허용 리다이렉트 목록은 application.yml에 명시된 allowlist만 통과하도록 한다.
L16: code: - Mock 모드는 local/dev 프로파일에서만 활성화된다고 가정한다.
L17: code: - 외부 LLM upstream은 OpenAI 호환 SSE(라인 단위 data: ...)를 제공한다고 가정한다.
L18: code: - Continue 플러그인은 SSE 기반 스트리밍 응답을 그대로 읽을 수 있다고 가정한다.
L19: blank line