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
| Route to `/premium-calculator` | 화면 진입 시 `/api/premium-calculator/calculate` 자동 호출, 세션 이전값과 무관하게 기본 3팩으로 재계산 후 결과 + 계산입력(`inputTreatyJoinAmounts`)을 렌더링 | Not verified (no browser/runtime UI available) |
| Route to `/premium-calculator?timestamp={ts}` | `POST /api/premium-calculator/calculate`에 `restoreByTimestamp=true,timestamp`를 보내 스냅샷 복원 계산 후 3팩 결과를 렌더링 | Not verified (no browser/runtime UI available) |
| Change query on same `/premium-calculator` route (`timestamp` only) | 컴포넌트 재마운트 없이도 복원/기본 계산 로직이 다시 실행되어 화면이 최신 링크 기준으로 갱신 | Not verified (no browser/runtime UI available) |
| Tap 추천설계 버튼(라이트/스탠다드/프리미엄) | 서버 재계산 없이 응답에 포함된 3팩 데이터 중 선택 인덱스 화면만 즉시 전환 | Not verified (no browser/runtime UI available) |
| Tap "변경" button by treaty in `/premium-calculator` | 바닥 팝업에서 선택 가능한 가입금액 버튼 목록이 즉시 노출(`0`은 `미가입`) | Not verified (no browser/runtime UI available) |
| Tap "변경" on different treaties consecutively in `/premium-calculator` | 클릭한 특약 코드 기준으로 팝업 대상이 매번 갱신되고, 선택 반영도 해당 코드에만 적용 | Not verified (no browser/runtime UI available) |
| Open amount bottom sheet in `/premium-calculator` | 현재 해당 특약의 가입금액 버튼이 선택 상태로 강조 표시됨 | Not verified (no browser/runtime UI available) |
| Tap child treaty row while parent amount is 0 | 부모특약 가입 필요 모달 표시, 확인 시 부모 특약 가입금액 선택 팝업으로 이동 | Not verified (no browser/runtime UI available) |
| Select amount for child treaty while parent amount is 0 | 자식의 `0 초과` 금액은 직접 선택 불가, 부모 가입 이후에만 허용 | Not verified (no browser/runtime UI available) |
| Change parent treaty amount to `미가입(0)` while children are joined | 자동 해제 대상 자식 특약 목록 안내 모달 표시, 확인 시 자식/손자 특약이 함께 `미가입` 처리됨 | Not verified (no browser/runtime UI available) |
| Select amount in bottom sheet in `/premium-calculator` | 현재 선택 추천설계 인덱스 + 특약 가입금액 payload로 `/api/premium-calculator/calculate` 재호출, 선택 설계만 교체 | Not verified (no browser/runtime UI available) |
| Tap blocked child treaty then move to parent in `/premium-calculator` | 부모특약 선택 팝업으로 이동하고, 부모 가입금액 적용 후 재계산 요청이 수행됨 | Not verified (no browser/runtime UI available) |
| Change parent amount quickly during in-flight recalculation in `/premium-calculator` | 오래된 응답은 무시되고 최신 가입금액 변경 요청이 우선 적용되어 최종 화면이 최신 상태와 일치 | Not verified (no browser/runtime UI available) |
| Tap "다시 계산" in `/premium-calculator` | 현재 선택 추천설계의 특약 가입금액 payload로 재계산 API 호출 후 3팩 상태를 유지한 채 선택 설계만 갱신 | Not verified (no browser/runtime UI available) |
| Initial route `/premium-calculator` (no timestamp) | `calculationMode=TEMPLATE`로 기본 3팩(1000/3000/5000) 재계산 후 렌더링 | Not verified (no browser/runtime UI available) |
| Change treaty amount and recalculate | `calculationMode=SINGLE`로 선택 추천설계 1건만 재계산/교체 | Not verified (no browser/runtime UI available) |
| Route `/premium-calculator?timestamp={ts}` | `calculationMode=COMPOUND` + `timestamp`로 timestamp 입력 1팩 + 기본 2팩 구성 | Not verified (no browser/runtime UI available) |
| Open treaty amount popup after lodash refactor in `/premium-calculator` | 클릭한 특약 코드 기준으로 팝업 타이틀/선택지/현재 선택금액이 정확히 동기화되어야 함 | Not verified (no browser/runtime UI available) |
| Apply amount from bottom sheet option buttons after lodash refactor | 선택 옵션 금액이 해당 특약에 반영되고 즉시 재계산 호출되어 결과 카드가 갱신되어야 함 | Not verified (no browser/runtime UI available) |
| Open popup when existing joinAmount is missing from selectable options | 잘못된 값 유지 없이 "첫 선택지 또는 0"으로 자동 보정되어 팝업 상태가 깨지지 않아야 함 | Not verified (no browser/runtime UI available) |
# Fcare 추천 데이터판 어드민

| 이벤트 | 기대 결과 | 확인 결과 |
|---|---|---|
| 어드민 진입 | 상품 106/109 추천 케이스 수 표시 | 초기 0/84 표시 확인 |
| 고객 조건 조회 | 설계 1·2 또는 명확한 없음 오류 표시 | 데이터 없음 오류 표시 확인 |
| 신규 등록 | 특약 행 저장 후 목록·케이스 수 갱신 | 1행 저장 및 1/84 갱신 확인 |
| 수정 | 변경값 저장 후 목록 반영 | 특약명 변경 반영 확인 |
| 마지막 특약 삭제 | 설계가 비므로 삭제 거부 | HTTP 409와 보호 메시지 확인 |
| 샘플 엑셀 업로드 | 업무 규칙 검사 없이 행 저장 | 1행 엑셀 저장 통합 테스트 통과 |
| 전체 엑셀 업로드 | 동일 버전 교체·DB 오류 시 롤백 | H2 통합 테스트 통과 |
| 검색 | 입력한 조건만 목록 SQL에 적용 | 빈 조건 전체 조회 확인 |
| 계산기 보험료 확인 | DB 추천 조회 후 기존 계산 호출 | 19860101/남/MID/CANCER에서 운영 계산 2건 성공 |
| 상세설계·셀프설계 | 기존 결과 흐름 유지 | 암 강화형 87,156원 및 특약 목록 셀프탭 반영 확인 |

# Samsung FCARE 추천 프런트

| 이벤트 | 기대 결과 | 확인 결과 |
|---|---|---|
| `/samsung-fcare-calculator` 화면 진입 | 생년월일/성별/보험료 구간/집중 보장 입력 표시, 기본값 MID/BALANCED 선택 | `http://127.0.0.1:5177/`에서 입력 4종과 기본 선택 확인 |
| 생년월일 `19860101` 입력 | 보험나이 41세 표시 | 41세 표시 확인 |
| 보험료 확인하기 클릭 | `/recommend-api/api/recommend/plans/search`로 DB 추천 조회 후 productType 109 기준 운영 계산 진행 | 백엔드 직접 호출과 Vite 프록시 호출 모두 planNo 1·2 응답 확인 |
| 추천 모달 표시 | DB 추천 planNo 1·2만 카드로 표시하고 실제 single 계산 보험료 표시 | 보통 기본형 53,281원, 균형 강화형 95,971원 표시 확인 |
| 추천 카드 선택 | 선택한 추천 single 결과를 기존 SF 셀프 탭에 반영 | 보통 기본형 선택 후 셀프 탭 53,281원, `recommendPlanNo` 입력 반영 확인 |
