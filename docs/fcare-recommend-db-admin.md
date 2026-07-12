# Fcare 추천 데이터판 샌드박스

## 변경 경계

기존 운영 보험료 계산 API와 계산 결과, 상세설계, 셀프설계 반영은 유지한다.

추천설계 생성 직전의 아래 값만 DB 조회 결과로 교체한다.

```text
productType
planNo 1 treatyList
planNo 2 treatyList
```

## 조회 흐름

```text
생년월일/성별/보험료 구간/집중 보장
→ 보험나이
→ 15~40: 106, 41~80: 109
→ M 또는 F 조회
→ 없을 때만 A 조회
→ 정확히 한 추천 케이스 확인
→ planNo 1·2 treatyList 생성
→ 기존 single 보험료 계산 두 건 병렬 호출
```

추천 케이스 키는 아래 7개 값이다.

```text
versionNo + productType + gender + ageFrom + ageTo + payType + focusType
```

## 파일 위치

- 백엔드: `backend/src/main/java/com/bomin/todo/recommend`
- MyBatis SQL: `backend/src/main/resources/mapper/RecommendMapper.xml`
- H2 DDL: `backend/src/main/resources/schema.sql`
- Oracle DDL: `backend/src/main/resources/db/oracle/fc_recommend_plan.sql`
- 프론트 추천 연동: `/Users/tmdduddlf/wdir/calculator1/src/features/recommend/recommend.ts`
- 프론트 어드민: `/Users/tmdduddlf/wdir/calculator1/src/features/recommend/RecommendAdmin.vue`
- 프론트 어드민 API: `/Users/tmdduddlf/wdir/calculator1/src/features/recommend/recommendAdmin.ts`
- 전체 엑셀: `/Users/tmdduddlf/wdir/calculator1/public/fcare-recommend-plan-84-cases.xlsx`

## API

```text
POST   /api/recommend/plans/search
POST   /api/recommend/admin/upload
GET    /api/recommend/admin/plans
GET    /api/recommend/admin/plans/{id}
POST   /api/recommend/admin/plans
PUT    /api/recommend/admin/plans/{id}
DELETE /api/recommend/admin/plans/{id}
GET    /api/recommend/admin/conditions/count
POST   /api/recommend/admin/conditions/search
```

## 현재 데이터 상태

로컬 데이터판은 상품별 7개 연령구간, 3개 보험료구간, 4개 집중보장을 조합해 84개씩 구성한다.
상품 106·109의 운영 LT 계산 응답에 포함된 실제 특약코드와 가입금액을 사용한다.
각 케이스에는 LT 가입금액의 기본형과 집중보장 가입금액을 높인 강화형이 있다.
이 데이터는 로컬 동작 검증용이며 회사 현업의 최종 승인을 받은 데이터판은 아니다.
84개 여부, 나이 범위, 설계 1·2, 중복 특약 등 업무 데이터는 엑셀 작성자가 확인한다.
서버는 xlsx 파일, RECOMMEND_PLAN 시트, 14개 컬럼, 단일 versionNo만 확인한다.

## 회사 소스로 옮길 부분

1. `FC_RECOMMEND_PLAN` DDL과 Mapper 조회 조건을 회사 DB 규칙에 맞춘다.
2. 회사의 기존 보험나이 계산 함수를 `RecommendService`에서 호출한다.
3. 회사의 기존 공통 응답과 예외 처리로 Controller 반환 형식을 감싼다.
4. `recommend.ts`의 `getBoardData` 주소를 회사 추천 조회 API로 바꾼다.
5. `createTreatyRequestList`에서 회사 운영 계산 Input의 특약코드 필드명만 맞춘다.
6. 기존 `productCalc`, 결과 모달, 상세설계, 셀프탭 코드는 유지한다.
