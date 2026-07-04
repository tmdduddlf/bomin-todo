# UI Event Checklist

| Event | Expected | Actual |
| --- | --- | --- |
| Page load | 상품 그룹과 기본 상품 마스터를 조회한다. | 통과: `팩 건강(일반)보험` 표시 확인 |
| Birth input | 숫자만 8자리까지 입력되고 보험나이가 갱신된다. | 통과: `19860101` 입력 후 보험나이 `41세` 표시 |
| Gender click | 남/여 선택 상태가 바뀐다. | 미실행: 이번 최종 검증은 기본 선택값 `남` 기준으로 추천 3회 호출과 결과 연결을 확인 |
| Submit calculator | 가입나이 검증 후 템플릿 계산 1회로 기준 결과를 받고, 종합형(라이트) 결과의 `treatyOverviewDtoList`에서 추천 설계 3건의 `treatyRequestList`를 만든 뒤 `planType=single` 계산 API를 병렬로 3번 호출한다. 응답 대기 중 로딩바를 띄우고 실제 API 보험료를 추천 모달에 표시한다. | 통과: 네트워크 요청 `productCalc` 총 4회. 템플릿 1회 후 single 추천 3회(`low`, `standard`, `high`)가 1ms 간격으로 시작됨. 추천 문구 표시, 오류 없음 |
| Recommendation select | 고객이 추천 설계를 선택하면 결과 화면으로 이동하고 선택 설계가 `셀프` 탭에 반영된다. | 통과: `비쌈` 선택 후 결과 화면 `셀프 월 보험료 120,864원` 표시. 운영 API 입력에 `planType: "single"`과 `treatyRequestList` 표시 |
| Plan tab click | 플랜 탭 클릭 시 상단 보험료와 `tabCustomInfo.activePackageTab` 기준 데이터가 바뀐다. | 통과: `종합형` 탭 클릭 후 상단 `97,753원`으로 변경 |
| Back to product | 결과 화면에서 상품 페이지로 돌아간다. | 미실행: 이번 변경 검증은 추천 모달/셀프 탭 연결을 우선 확인 |
