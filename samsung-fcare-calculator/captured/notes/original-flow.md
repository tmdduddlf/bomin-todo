# Original Bundle Flow Notes

수집일: 2026-07-03

## Captured Files

- `assets/productDetail-BS69oiQr.js`
- `assets/BirthInputModal.js`
- `assets/ProductPlanCalculateResultView.js`
- `assets/index-6P-mUIzw.js`
- `assets/CalculateResultLifeComponent.js`
- `assets/FinanceCalcComponentData.js`

## Key Flow

1. `/fcare.eds` 상품 상세 진입
2. 상품 그룹 조회: `/api/pd/pn/getGrpIdNPrdtTypCdsByUrl`
3. 상품 마스터 조회: `/api/pd/pn/getPrdtMst`
4. 보험료 확인 버튼 클릭
5. `BirthInputModal`에서 생년월일/성별 입력
6. 보험나이 기준으로 팩 건강보험 일반/시니어 코드 결정
7. 계산 결과 페이지 진입: `/product/plan/ProductPlanCalculateResultView/:proType`
8. 계산 API 호출: `/api/pd/pn/productCalc`

## Calculator Flow Added

- `CalculateResultLifeComponent`는 상품 마스터의 `prdtPlanList`와 연령별 `inputDataByAge.defaultData`를 기준으로 탭 배열을 만든다.
- 기본 계산은 `planType: "template"` 성격의 입력으로 `/pd/pn/productCalc`를 호출한다.
- 탭 변경/조건 변경 재계산은 `planType: "single"` 입력으로 같은 `/pd/pn/productCalc`를 다시 호출한다.
- 계산 결과 배열의 보험료로 탭 타이틀을 갱신하고, 현재 탭 인덱스는 계산 store의 `setCurrentPlanIndex`에 저장한다.
- FCARE 가입 직전에는 `calculateType === "CALCULATE_TYPE_ALL"`이면 현재 탭 인덱스를 `CC`, `LT`, `SF` 중 하나로 변환해 `selectedPackageTab`에 세팅한다.
- `SF`(셀프) 선택 시 `/pd/pn/updateFcarePlanSimpleInput`로 현재 입력값을 저장한 뒤 `/pd/pn/enterSubscribe`로 진입한다.

## Product Codes

- `106`: FCARE_NORMAL
- `109`: FCARE_SENIOR_NORMAL

운영 번들은 minified compiled JS라 원본 `.vue` SFC와 변수명은 복원되지 않습니다. 이 프로젝트의 `src`는 흐름을 따라 읽기 쉽게 재구성한 실험 코드입니다.
