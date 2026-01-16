# PLAN

## 테스트
- [ ] 백엔드 계산/검증/주문 생성 유닛 테스트 추가
- [ ] 프론트 스토어/컴포넌트 동작 테스트 추가(가능한 범위)
- 예상 변경 파일: `backend/src/test/java/...`, `frontend/tests/...`

## 구현
- [ ] 백엔드 계산/검증/주문 생성 로직 분리
- [ ] In/Out DTO + Builder 패턴 적용
- [ ] 프론트 Pinia store 중심 상태 관리로 리팩토링
- [ ] 입력/결과 컴포넌트 분리
- 예상 변경 파일: `backend/src/main/java/...`, `frontend/src/stores/...`, `frontend/src/components/...`, `frontend/src/App.vue`

## 리뷰
- [ ] 엣지케이스/검증 메시지 재점검
- [ ] 불필요한 의존/복잡도 제거

## 정리
- [ ] `RUN.md` 갱신
- [ ] 변경 요약 및 검증 커맨드 기록
