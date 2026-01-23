보험료 계산 결과 팝업에 납입기간 선택 버튼을 포함한 데모 페이지를 신규 라우트(/demo/insurance-premium-period)로 추가했다. 버튼 클릭 시 bottom sheet가 열리고, Spring Boot mock API에서 납입기간 리스트를 불러와 선택하면 결과 팝업의 현재 선택값이 갱신된다. API 실패/빈 목록/파싱 오류는 bottom sheet 내부에서만 에러/재시도/닫기를 제공하며, 결과 팝업 로직에는 영향을 주지 않도록 fallback 처리했다.

폐쇄망 반입을 위한 Patchbook API(/__patchbook)와 관리 UI(/patchbook)를 추가하여 패치 묶음을 목록/상세로 확인하고, SUMMARY/APPLY_GUIDE/FILELIST/DIFF/FILES를 복붙할 수 있게 했다. Patchbook는 local/dev 프로필에서만 활성화된다.
