# Samsung Fcare Calculator Lab

로컬에서 삼성 팩 건강보험 상품 페이지의 계산기 흐름을 실험하기 위한 Vue 3 프로젝트입니다.

## 개발 스펙

- Vue `3.4.19`
- Pinia `2.1.7`
- TypeScript `5.2.2`
- Vite `5.1.4`
- vue-tsc `1.8.27`

## 구조

- `captured/assets/`: 운영 페이지에서 내려받은 핵심 번들 스냅샷
- `src/services/directApi.ts`: 운영 API proxy 호출
- `src/services/fcareCalculator.ts`: 생년월일 검증, 보험나이, 상품코드 결정, 계산 payload 생성
- `src/stores/fcareStore.ts`: 원본 흐름 기준 상태 관리
- `src/components/ProductPage.vue`: 상품 페이지 + 계산기 입력
- `src/components/ResultPage.vue`: 계산 결과 화면

## 원본 흐름 매핑

- `productDetail-BS69oiQr.js`의 `Ht`: 보험료 확인 버튼 핸들러
- `BirthInputModal.js`: 생년월일/성별 입력 및 가입나이 검증
- `index-6P-mUIzw.js`의 product/calculator store: `getBasInpt`, `productCalc`
- `ProductPlanCalculateResultView.js`: 계산 결과 및 가입 진입

## 실행

```bash
npm install
npm run dev
```

Vite proxy가 `/api` 요청을 `https://direct.samsunglife.com/api`로 전달합니다.
