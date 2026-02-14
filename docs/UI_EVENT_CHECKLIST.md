# UI event checklist (Bomin Homework Quest)

| Event | Expected outcome | Actual result |
| --- | --- | --- |
| Submit login form | 세션 생성 + 대시보드로 이동 | Not verified (no browser/runtime UI available) |
| Tap logout | 세션 종료 + 로그인 화면 이동 | Not verified (no browser/runtime UI available) |
| Add homework | 숙제 등록 + 목록 반영 | Not verified (no browser/runtime UI available) |
| Tap "수정" (미완료 숙제) | 카드가 인라인 편집 모드로 전환되고 입력 필드가 채워짐 | Not verified (no browser/runtime UI available) |
| Tap "수정" (완료 숙제) | 수정 버튼이 노출되지 않아 수정 진입 불가 | Not verified (no browser/runtime UI available) |
| Submit edit form ("수정 저장") | 변경 필드만 저장되고 카드가 일반 모드로 복귀 | Not verified (no browser/runtime UI available) |
| Tap "취소" in edit mode | 저장 없이 편집 모드를 종료하고 기존 값 유지 | Not verified (no browser/runtime UI available) |
| Tap "타이머 시작" | 타이머 화면 이동 + 카운트다운 시작 | Not verified (no browser/runtime UI available) |
| Tap pause/resume | 타이머 정지/재개, 남은 시간 유지 | Not verified (no browser/runtime UI available) |
| Tap "Challenge Complete!" | 숙제 완료 처리 + 완료 화면 이동 + 별/레벨 갱신 | Not verified (no browser/runtime UI available) |
| Toggle complete | 완료/미완료 상태 전환 | Not verified (no browser/runtime UI available) |
| Reach 5 stars in current level | stars가 0으로 리셋되고 level이 +1 | Not verified (no browser/runtime UI available) |
| Toggle completed task back to incomplete | 완료 상태는 해제되지만 누적 stars/level은 유지 | Not verified (no browser/runtime UI available) |
| Tap "레벨업 이펙트 미리보기" | 테스트용 레벨업 이펙트가 즉시 재생 | Not verified (no browser/runtime UI available) |
| Delete homework | 목록에서 제거 | Not verified (no browser/runtime UI available) |
| Admin login (admin/admin) | 관리자 페이지 진입 가능 | Not verified (no browser/runtime UI available) |
| Admin create user | 회원 목록에 추가 | Not verified (no browser/runtime UI available) |
| Admin update user | 회원 정보 갱신 | Not verified (no browser/runtime UI available) |
| Admin delete user | 회원 삭제 | Not verified (no browser/runtime UI available) |
| Store state events (todo/manual-order/sentence/groq/insurance) | 스토어 구현 방식 변경(Options→Composition) 후에도 기존 입력/클릭/조회 이벤트 결과가 동일해야 함 | Type/Lint/Build/Test verified; UI click-path not verified in this environment |
| Tap "타상품페이지 전환 테스트" in `/uw-sim` | 최초 전산심사 메시지 리스트 기준 특약 제거 + 재계산 후 `/uw-other-product`로 이동 | Not verified (no browser/runtime UI available) |
| Tap "부담보 프로세스 테스트" in `/uw-sim` | 부담보 메시지 리스트 기준 특약 제거 + 재계산 후 `/uw-other-product`로 이동 | Not verified (no browser/runtime UI available) |
| Load `/uw-other-product` after transfer run | 절감 전/후 보험료, 제거 특약, 고객 안내 메시지 표시 | Not verified (no browser/runtime UI available) |
| Route to `/premium-calculator` | 화면 진입 시 `/api/premium-calculator/calculate` 자동 호출 후 응답 데이터 기준으로 그룹/결과 렌더링 | Not verified (no browser/runtime UI available) |
| Tap "변경" button by treaty in `/premium-calculator` | 바닥 팝업에서 가입금액 `select` 박스가 열리고 선택 가능한 목록(`0`은 `미가입`)이 노출 | Not verified (no browser/runtime UI available) |
| Tap "변경" on different treaties consecutively in `/premium-calculator` | 클릭한 특약 코드 기준으로 팝업 대상이 매번 갱신되고, 선택 반영도 해당 코드에만 적용 | Not verified (no browser/runtime UI available) |
| Open amount bottom sheet in `/premium-calculator` | 현재 해당 특약의 가입금액이 `select` 기본값으로 선택됨 | Not verified (no browser/runtime UI available) |
| Tap child treaty row while parent amount is 0 | 부모특약 가입 필요 모달 표시, 확인 시 부모 특약 가입금액 선택 팝업으로 이동 | Not verified (no browser/runtime UI available) |
| Select amount for child treaty while parent amount is 0 | 자식의 `0 초과` 금액은 직접 선택 불가, 부모 가입 이후에만 허용 | Not verified (no browser/runtime UI available) |
| Change parent treaty amount to `미가입(0)` while children are joined | 자동 해제 대상 자식 특약 목록 안내 모달 표시, 확인 시 자식/손자 특약이 함께 `미가입` 처리됨 | Not verified (no browser/runtime UI available) |
| Select amount in bottom sheet in `/premium-calculator` | 선택값 반영 후 `/api/premium-calculator/calculate` 재호출, 재계산 응답으로 화면 동기화 | Not verified (no browser/runtime UI available) |
| Tap blocked child treaty then move to parent in `/premium-calculator` | 부모특약 선택 팝업으로 이동하고, 부모 가입금액 적용 후 재계산 요청이 수행됨 | Not verified (no browser/runtime UI available) |
| Change parent amount quickly during in-flight recalculation in `/premium-calculator` | 오래된 응답은 무시되고 최신 가입금액 변경 요청이 우선 적용되어 최종 화면이 최신 상태와 일치 | Not verified (no browser/runtime UI available) |
| Tap "다시 계산" in `/premium-calculator` | 현재 특약별 가입금액 payload로 재계산 API 호출 후 화면 갱신 | Not verified (no browser/runtime UI available) |
