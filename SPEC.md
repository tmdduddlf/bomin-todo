# SPEC

## 요구사항
- 초2 아동(보민)의 “숙제별 제한시간 수학 문제 풀기”를 게임화한 모바일 웹앱을 구현한다.
- Vue 3 + TypeScript + Vite + Vue Router + Pinia 기반 화면(/login, /, /timer, /success)을 제공한다.
- 관리자 회원 관리 화면 `/admin/users`를 제공한다(관리자 로그인 필요).
- 대시보드/타이머/성공 화면은 Stitch 산출물의 구성/톤(초록 포인트, 둥근 카드, 부드러운 그림자)을 따른다.
- 숙제/타이머/별·레벨 흐름으로 달성감을 강조하고, 긍정적인 문구를 유지한다.
- 등록된 숙제 카드는 인라인 수정(제목/카테고리/제한시간) 저장/취소 흐름을 제공하며, 완료된 숙제는 수정할 수 없다.
- 로그인 사용자별 숙제/달성 상태를 DB로 관리한다.
- 별/레벨 히스토리는 DB에 누적 저장하고, 별 5개마다 레벨 1이 오른다.
- UW(전산심사) 시뮬레이션 랩 화면(`/uw-sim`)에서 정상 5건 + 예외 5건 목케이스를 프론트→백엔드로 실행 검증한다.
- UW 테스트 케이스(`/uw-sim/run-case`) 재호출은 최대 1회로 제한하고, 2회 이상 필요하면 `REINVOKE_LIMIT`으로 종료한다.
- 테스트 케이스 목데이터는 화면(프론트)에서 백엔드로 전송한다.
- `/uw-sim`에서 타상품 전환 테스트를 실행하면 최초 전산심사 메시지 리스트를 기반으로 특약을 제거/재계산하고 `/uw-other-product`로 전환한다.
- `/uw-sim`에서 부담보 프로세스 테스트를 실행하면 부담보 기준 메시지 리스트를 기반으로 특약을 제거/재계산하고 `/uw-other-product`로 전환한다.
- 타상품 전환/부담보 전산심사 프로세스는 "상품별 입력 전처리 -> 가설 재계산 -> ERP 전산심사 -> 한도초과 특약 최소금액 하향 -> 재기호출 -> 그래도 한도초과면 특약 제거 -> 재기호출" 순서로 동작한다.
- 타상품 전환/부담보 프로세스는 공통 파이프라인(특약제거 → 재계산 → UW 인풋 재구성 → 재심사 → 보험료 변동 안내)으로 동작한다.
- `/uw-other-product` 화면은 절감 전/후 보험료와 제거 특약, 고객 안내 메시지를 표시한다.
- 보험료 계산기 화면(`/premium-calculator`)은 그룹별 보장항목을 표시하고 바닥 팝업으로 가입금액 선택을 지원한다.
- 보험료 계산기 화면은 라이트팩/스탠다드팩/프리미엄팩 3개 추천설계를 동시에 표시하고, 선택 인덱스를 유지한다.
- 보험료 계산기 화면은 마운트 시 보험료 계산 API를 즉시 호출하고, 세션 과거값과 무관하게 기본 3팩(1000/3000/5000)으로 계산한 응답 데이터로 화면 전체를 구성한다.
- 가입금액 변경 시 선택된 추천설계 인덱스에 대해서만 보험료 계산 API를 재호출해 교체한다.
- 보험료 계산 API 호출 시 `calculationMode(TEMPLATE|SINGLE|COMPOUND)` + 특약별 가입금액 + 추천설계 인덱스 + designInputKey를 전송하고, 결과로 3개 추천설계(각 결과의 timestamp/index 포함)를 표시한다.
- 공유 링크(timestamp) 진입 시에는 `calculationMode=COMPOUND` + `timestamp`로 동일한 `POST /api/premium-calculator/calculate`를 호출한다.
- 각 추천설계 계산 결과에는 실제 계산에 사용한 입력 특약별 가입금액(`inputTreatyJoinAmounts`)이 포함되어야 한다.
- timestamp 쿼리스트링으로 특정 입력 스냅샷을 복원 계산할 수 있어야 하며, 결과는 항상 추천설계 3개를 반환한다.
- 특약은 부모-자식 관계를 가질 수 있으며, 부모 미가입 상태에서는 자식 특약 가입금액을 0으로 제한한다.
- 신규 CC/SF 보험료 패키지 화면(`/premium-calculator-packages`)은 기존 premiumcalc와 완전히 분리된 신규 API와 신규 계산 로직만 사용한다.
- 신규 셀렉트 샘플 화면(`/select-page`)은 부모 페이지가 5개 셀렉트의 아이템/선택 상태를 단일 소스로 관리하고, 공통 셀렉트 자식 컴포넌트는 표시/변경 전달만 담당하며, 쿼리스트링 `src`로 유입경로를 식별한다.
- 운명공동체 특약 샌드박스(`/sandbox/manda-treaty`)는 프론트 하드코딩 데이터만 사용하며, `userChangedTreatyList`를 순회해 `mandaTreatyMap`에 묶인 특약을 찾고 모달 확인 후 활성/비활성 및 가입금액을 함께 변경하며, 취소 시 선택 전 상태로 복귀한다.
- 신규 CC/SF 화면은 추천 탭(`cc`)과 셀프 탭(`sf`)을 제공하고, 원천 계산결과는 항상 2칸짜리 `planTabList`로 관리한다(`planTabList[0]`=추천탭, `planTabList[1]`=셀프탭).
- 신규 CC/SF 화면의 특약 데이터 명칭은 `treatyList`로 통일하고, 공통 가입금액 선택지는 `0/500/1000/1500/2000`만 허용한다.
- 신규 CC/SF 백엔드는 `POST /api/premium-ccsf/calculate` 단일 엔드포인트를 제공하며, `planType(template|compound|single)` + `treatyRequestList([{id, joinAmount}])`로 동일 계산 API를 호출한다.
- `FcareRules` 규칙 엔진은 설계 특약 리스트를 입력받아 필수/배타/가입나이/가입금액/그룹 연쇄 룰을 `while(changed)`로 안정화 적용하고, 제거 특약 id 및 제거 사유를 계산할 수 있어야 한다.
- 신규 CC/SF 화면은 일반 새로고침 시 `planType=template`, `timestamp` 공유 진입 시 `planType=compound`, 화면 수정 후 재계산 시 `planType=single`으로 계산한다.
- 최초 `template/compound` 계산 응답은 현재 탭 표식과 무관하게 `planTabList[0]`, `planTabList[1]`를 모두 채우고, 이후 `single` 계산 응답은 `inputObj.selectedPackageTab`, `inputObj.selectedCcIndex`를 기준으로 `synchronize`가 해당 탭 슬롯과 `tabCustomInfo`를 동기화한다.
- `추천 패키지탭`/`셀프 패키지탭` 클릭은 재계산이 아니라 캐시 복원으로 처리하고, 실제 재계산은 추천 카드 클릭 또는 셀프 조건 변경 때만 발생한다.
- 실제 화면 렌더링은 현재 선택된 탭 슬롯 원천 데이터(`planTabList[0]` 또는 `planTabList[1]`)를 가공한 반응형 `tabCustomInfo`를 사용한다.
- 로컬 확인용 개발 서버는 `scripts/local-dev.sh`로 기동하며, 프론트 5175 / 백엔드 8085 기준으로 최신 소스를 반영해 재기동할 수 있어야 한다.
- 수동 무한매수 보조 화면 기능(3개 주문 표시)을 유지하면서 계산/검증/주문생성 로직을 리팩토링한다.
- 백엔드/도메인 로직은 계산, 검증, 주문 생성 책임을 분리한다.
- 입력은 In DTO, 출력은 Out DTO만 노출하며 내부 모델 직접 노출을 금지한다.
- DTO는 Builder 패턴으로 생성한다.
- 필수 입력 검증(평단/기준가/금액/비율/가산율/익절률/라운딩/NaN)을 보장한다.
- 라운딩 규칙은 기본 정수 내림이며 소수점 허용 옵션을 지원한다.
- 엣지케이스(비율 합계 불일치, 금액 부족으로 수량 0, 과도한 소수, 통화 단위 혼동)를 정의하고 테스트로 고정한다.
- 프론트는 Pinia store 중심으로 상태를 공유하고, 자식은 props/emit 또는 store action 호출만 사용한다.
- 주문 리스트는 입력값 변경 시 즉시 갱신된다.
- Groq SSE 스트리밍 데모용 API(/api/groq/stream)와 화면을 제공한다.
- Groq SSE 데모 화면에 토큰 usage(프롬프트/완성/합계)를 표시한다.
- Groq SSE 데모 화면은 네오브루탈리즘 톤의 Bento Grid 레이아웃으로 카드(채팅/프리셋/옵션/메트릭)를 구성한다.
- 문장(TODO/명언) CRUD, 달력 기반 실천 기록, 3컷 만화 이미지 관리 화면을 추가한다.
- Downloads/temp 경로에 다중 이미지를 업로드하고 절대경로를 복사하는 화면을 제공한다.

## 비요구사항
- 기능 추가, 대규모 UI 재설계는 범위 밖이다.

## 인터페이스
- 백엔드
  - In DTO: 주문 계산 요청 입력값
  - Out DTO: 주문 요약, 경고/에러, 주문 항목 리스트
  - 계산/검증/주문생성 클래스로 분리
- 인증/숙제
  - `POST /api/password-auth/login` (미가입 시 자동 생성)
  - `GET /api/password-auth/me`
  - `POST /api/password-auth/logout`
  - `GET /api/quests`
  - `POST /api/quests`
  - `PUT /api/quests/{id}`
  - `DELETE /api/quests/{id}`
  - `GET /api/admin/users`
  - `POST /api/admin/users`
  - `PUT /api/admin/users/{id}`
  - `DELETE /api/admin/users/{id}`
  - `POST /api/uw-sim/run-case`
  - `POST /api/uw-sim/run-all`
  - `POST /api/uw-sim/run-transfer`
  - `POST /api/uw-sim/run-burden`
  - `POST /api/premium-calculator/calculate`
  - `GET /api/premium-calculator/calculate/by-input?timestamp={ts}`
  - `POST /api/premium-ccsf/calculate`
- 프론트
  - Pinia store: 입력값, 계산결과, 에러/경고 상태
  - 화면 컴포넌트: 입력 폼, 요약, 주문 리스트
- 문장 실천 관리: 문장 리스트/입력, 달력 토글, 3컷 이미지 입력/표시
- 임시 이미지 업로드: 다중 파일 업로드 + 결과 경로 복사 + 실패 목록 노출

## 문장 실천 관리 상세
- 라우트: 관리자 `/admin/sentences`, 목록 `/phrases`, 상세 `/phrases/{id}`, 관리자 상세 `/admin/sentences/{id}`
- 시작 화면에서 “문장 실천 관리” 카드로 진입한다.
- 문장 리스트 항목 옆에 문구 복사 버튼을 제공한다.
- 복사 버튼 클릭 시 토스트로 성공/실패를 안내한다.
- 문장 리스트는 기본 접힘 상태이며, 말줄임 처리 후 아이콘으로 펼침/접힘을 표시한다.
- 문장 리스트 상단에 검색 입력을 제공해 키워드로 즉시 필터링한다.
- 문장 리스트는 인스타그램 피드처럼 이미지가 상단에, 캡션이 하단에 배치된 카드형 레이아웃을 따른다.
- 문구 목록은 리스트 전용 화면으로 제공하며, 항목 클릭 시 상세 페이지로 이동한다.
- 문장 상세(수정/달력/이미지)는 리스트와 분리된 상세 페이지에서 제공한다.
- 관리자 화면에서 문구 목록으로 이동하는 버튼을 제공한다.
- 관리자/상세 화면은 좌측 사이드바와 우측 본문으로 구성된 2열 레이아웃을 따른다.
- 상세 저장 성공 시 토스트를 노출한 뒤 목록으로 복귀하고, 저장한 카드로 자동 스크롤/하이라이트한다.
- 이미지 업로드 UI는 문장별 단일 입력이며, 최대 1장까지만 등록한다.
- 달력과 3컷 이미지는 세부 섹션으로 접고 펼칠 수 있다.
- 등록된 이미지는 썸네일 클릭 시 모달에서 확대되며 이전/다음으로 넘겨볼 수 있다.
- 서버 업로드 파일 크기 제한은 적용하지 않는다.
- 문장 데이터: id, text, createdAt, updatedAt
- 실천 기록: sentenceId + date(YYYY-MM-DD) + done
- 이미지: sentenceId + panelIndex(1~3) + imageUrl(파일 경로)
- API
  - `GET /api/sentences`
  - `POST /api/sentences`
  - `PUT /api/sentences/{id}`
  - `DELETE /api/sentences/{id}`
  - `GET /api/sentences/{id}/practice?month=YYYY-MM`
  - `POST /api/sentences/{id}/practice/toggle`
  - `GET /api/sentences/{id}/images`
  - `POST /api/sentences/{id}/images` (multipart, files)
  - `DELETE /api/sentences/{id}/images/{panelIndex}`
- 이미지 저장 방식: 서버 로컬 파일 저장 + 이미지 URL 제공
  - 업로드 파일 타입은 image/*만 허용
  - 최대 3장까지 저장하고 그 외 요청은 400 처리
- 저장 위치: `data/sentence-images/{sentenceId}/`

## 임시 이미지 업로드
- 라우트: `/uploads/temp-images`
- 시작 화면에서 “이미지 업로드” 카드로 진입한다.
- 다중 업로드를 기본으로 제공하며 드래그앤드롭과 파일 선택을 지원한다.
- 업로드 성공 시 저장된 파일의 절대경로와 temp 디렉토리 절대경로를 보여준다.
- 개별 경로 복사/전체 복사를 제공하고 토스트로 성공/실패를 안내한다.
- 업로드 실패/부분 성공 시 실패 항목과 이유를 함께 표시한다.
- API
  - `POST /api/uploads/images` (multipart, files)

## 에러/경고
- 필수값 누락/0/음수/NaN
- 비율 합계 불일치
- 수량 0 또는 금액 부족
- 과도한 소수/라운딩 문제

## 엣지케이스
- 비율 합계가 1이 아닌 경우(0.99/1.01 포함)
- 금액이 너무 작아 수량이 0이 되는 경우
- 소수점 허용/정수 내림 전환 시 수량 변화
- 기준가 타입 변경 시 계산 일관성

## 완료조건 (Acceptance Criteria)
- /login, /, /timer, /success 라우팅이 정상 동작한다.
- 아이디/비밀번호 로그인 시 미가입 계정은 자동 생성되고 세션이 유지된다.
- 숙제 등록/수정/삭제/완료 토글이 정상 동작한다.
- 타이머 시작 → pause/resume, 0초 도달 시 Time’s Up 상태 표시.
- Challenge Complete → 성공 화면, stars는 0~4 범위에서 +1되고 5 도달 시 0으로 리셋되며 level은 +1 갱신.
- `/uw-sim`에서 전체 실행 시 10개 목케이스 결과를 확인할 수 있고, 정상/예외 각 5개가 기대코드와 일치한다.
- `/uw-sim`의 타상품 전환 테스트 실행 후 `/uw-other-product`에서 보험료 인하 안내(절감액 포함)를 확인할 수 있다.
- `/uw-sim`의 부담보 프로세스 테스트 실행 후 `/uw-other-product`에서 보험료 인하 안내(절감액 포함)를 확인할 수 있다.
- `/uw-sim`의 타상품 전환/부담보 프로세스는 한도초과 특약에 대해 최소금액 조정 1회, 제거 1회를 포함해 최대 2회 재기호출 로그를 남길 수 있다.
- `/premium-calculator`에서 그룹별 보장금액 선택 팝업이 정상 동작하고, 계산 결과에 보장항목/보장금액이 표시된다.
- `/premium-calculator`에서 추천설계 3팩이 표시되고, 선택한 추천설계만 재계산되어 세션 상태가 유지된다.
- `/premium-calculator?timestamp={ts}` 진입 시 DB 입력 스냅샷 기반으로 추천설계 3팩이 복원 계산된다.
- `/premium-calculator-packages`에서 CC 추천 카드 선택, SF 자동 전환, CC/SF 복원이 정상 동작한다.
- `/premium-calculator-packages?timestamp={ts}` 진입 시 신규 CC/SF snapshot 기준으로 화면 상태가 복원된다.
- 계산/검증/주문 생성 로직이 분리되어 테스트로 고정된다.
- In/Out DTO만 외부에 노출되고 Builder 패턴으로 생성된다.
- Pinia store 기반으로 입력/출력이 동기화된다.
- 화면에서 주문 리스트가 즉시 갱신된다.
- 테스트 및 빌드 커맨드가 통과한다.
- 문장 CRUD/달력 토글/3컷 이미지 등록이 정상 동작한다.

## 보민 수학 퀘스트 연구 근거 요약
- 최근 연구는 수학 학습에서 게임화 요소(목표/즉시 피드백/보상/진척 시각화)가 참여도와 지속성을 높이는 데 유효하다고 보고한다.
- 초등 대상 연구에서도 짧은 목표 구간/성취 피드백/캐릭터 기반 격려가 수학 학습 몰입에 긍정적으로 작동한다는 결과가 있다.
- 타이머 기반 과제는 짧고 명확한 목표와 결합할 때 도전감을 높이고, 과도한 압박을 피하기 위해 긍정 피드백/재도전 동기를 함께 제공하는 것이 권장된다.

## 전시관 갤러리
- `/gallery` 라우트는 시작 화면의 갤러리 카드로 진입하며, 메탈카드봇 W 아크의 캐릭터를 큐레이션한 그리드/모달 경험을 제공한다.
- 각 캐릭터 카드는 플레이스홀더 이미지(색상 + 이니셜) 헤더, 1~3줄 요약, 상세 보기 버튼을 포함하고, 클릭 시 모달로 자세한 설명과 태그를 노출한다.
- 캐릭터 데이터 스키마는 `id`, `name`, `summary`, `detail`, `highlightPoints`, `tags`, `accent`, `imageHint`으로 정의하며, 프론트/백엔드에 동일하게 유지해 seed 데이터와 API를 동기화한다.
- 백엔드 API `/api/exhibition/characters` 및 `/api/exhibition/characters/{id}`에서 위 스키마로 데이터를 제공하고, 향후 이미지 URL이 추가돼도 대응 가능해야 한다.
# Fcare 추천 데이터판

- 추천 케이스는 `versionNo/productType/gender/ageFrom/ageTo/payType/focusType` 유일 조합이다.
- 로컬 데이터판의 상품별 84개는 `7개 연령구간 × 3개 보험료구간 × 4개 집중보장`으로 구성한다.
- 활성 추천 케이스 84개는 상품별 목표 건수로 화면에 표시하며 업로드를 막는 조건으로 사용하지 않는다.
- planNo 1·2, 나이 범위, 중복 특약 등 업무 데이터의 정확성은 엑셀 작성자가 확인한다.
- 서버는 xlsx 파일, 시트, 컬럼처럼 엑셀을 읽는 데 필요한 최소 형식만 확인한다.
- 고객 성별 M/F 조회 결과가 없을 때만 A를 조회한다.
- DB 조회 결과는 기존 보험료 계산 API의 `productType/treatyList` 입력으로 변환한다.
- `samsung-fcare-calculator` 프런트는 프런트 하드코딩 추천 3건을 만들지 않고, `/recommend-api/api/recommend/plans/search`의 DB 추천 planNo 1·2를 single 계산 입력 2건으로 변환한다.
- DB 추천 특약의 `treatyCode`는 LT seed 결과의 특약코드와 매칭하고, productCalc 요청에는 seed의 기존 특약 식별값과 DB `joinAmount`를 사용한다.
- `samsung-fcare-calculator` 상품 첫 화면은 프로토타입과 같은 모바일 상품 이미지와 하단 생년월일/성별 입력 영역으로 구성한다.
- 보험료 구간은 하단 시트에서 선택하며 선택 즉시 집중 보장 단계로 이동하고, 집중 보장을 선택하면 별도 시작 버튼 없이 추천 계산을 시작한다.
- 추천 계산 중에는 같은 하단 시트에 AI 분석 상태를 표시하고, 완료 후 추천 2건·비교 안내·상세설계·셀프설계 연결을 제공한다.
