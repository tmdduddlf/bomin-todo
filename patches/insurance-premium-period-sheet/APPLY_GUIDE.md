1) patches/insurance-premium-period-sheet/src 아래의 파일들을 프로젝트 루트에 동일 경로로 복사한다.
2) local/dev 프로필 사용 시 patchbook API가 활성화된다. 필요하면 application-local.yml 또는 application-dev.yml의 patchbook.enabled 값을 확인한다.
3) 백엔드 검증: backend 디렉터리에서 `./mvnw test` 실행.
4) 프론트엔드 검증: frontend 디렉터리에서 `npm run build` 실행.
5) 브라우저에서 /demo/insurance-premium-period 로 이동해 납입기간 bottom sheet 동작을 확인한다.
6) /patchbook 와 /patchbook/:slug 에서 패치 목록/상세 복붙 UI가 동작하는지 확인한다.
