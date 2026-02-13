package com.bomin.todo.premiumcalc.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * 보험료 계산기에서 주고받는 DTO 모음.
 * 파일 수를 줄이기 위해 한 곳에 모아 관리한다.
 */
public final class PremiumCalculatorDto {
    private PremiumCalculatorDto() {
    }

    /** 계산기 기본 특약 정보(화면 표시 + 선택 옵션 포함). */
    public static class TreatyConfigDto {
        // 설명: 화면 정렬/식별용 내부 ID
        // 기능: 고정 베이스 데이터 순서 관리
        // 예시: 1, 2, 3 ...
        private int id;
        // 설명: 특약 코드
        // 기능: 프론트/백엔드에서 특약을 식별하는 키
        // 예시: "cd1"
        private String cd;
        // 설명: 화면 그룹명
        // 기능: 그룹 카드 단위 렌더링
        // 예시: "암그룹"
        private String groupName;
        // 설명: 보장명
        // 기능: 사용자에게 노출되는 보장 항목명
        // 예시: "암보장1"
        private String coverageName;
        // 설명: 특약명
        // 기능: 보장명 하위 라벨로 상세 특약명 표시
        // 예시: "암특약1"
        private String treatyName;
        // 설명: 기본 가입금액(만원)
        // 기능: 초기 selectedByCd 값의 기본값
        // 예시: 1000
        private int defaultJoinAmount;
        // 설명: 부모 특약 코드
        // 기능: 부모 미가입이면 자식 가입금액을 0으로 제약
        // 예시: cd2의 parentCd="cd1"
        private String parentCd;
        // 설명: 선택 가능한 가입금액 목록(만원)
        // 기능: 바텀시트 옵션과 서버 정규화 기준
        // 예시: [0, 500, 1000, 1500]
        private List<Integer> selectableJoinAmounts = new ArrayList<Integer>();

        public int getId() {
            return id; // id 값을 반환
        }

        public void setId(int id) {
            this.id = id; // id 값을 저장
        }

        public String getCd() {
            return cd; // 특약 코드를 반환
        }

        public void setCd(String cd) {
            this.cd = cd; // 특약 코드를 저장
        }

        public String getGroupName() {
            return groupName; // 그룹명을 반환
        }

        public void setGroupName(String groupName) {
            this.groupName = groupName; // 그룹명을 저장
        }

        public String getCoverageName() {
            return coverageName; // 보장명을 반환
        }

        public void setCoverageName(String coverageName) {
            this.coverageName = coverageName; // 보장명을 저장
        }

        public String getTreatyName() {
            return treatyName; // 특약명을 반환
        }

        public void setTreatyName(String treatyName) {
            this.treatyName = treatyName; // 특약명을 저장
        }

        public int getDefaultJoinAmount() {
            return defaultJoinAmount; // 기본 가입금액을 반환
        }

        public void setDefaultJoinAmount(int defaultJoinAmount) {
            this.defaultJoinAmount = defaultJoinAmount; // 기본 가입금액을 저장
        }

        public String getParentCd() {
            return parentCd; // 부모 특약코드를 반환
        }

        public void setParentCd(String parentCd) {
            this.parentCd = parentCd; // 부모 특약코드를 저장
        }

        public List<Integer> getSelectableJoinAmounts() {
            return selectableJoinAmounts; // 선택 가능한 가입금액 목록 반환
        }

        public void setSelectableJoinAmounts(List<Integer> selectableJoinAmounts) {
            this.selectableJoinAmounts = selectableJoinAmounts == null ? new ArrayList<Integer>() : selectableJoinAmounts; // null 방지
        }
    }

    /** 계산기 초기 설정 응답. */
    public static class ConfigResponseDto {
        // 설명: 계산기에서 사용할 전체 특약 기준 데이터판
        // 기능: 초기 화면 렌더링 및 선택지/룰 정의 전달
        private List<TreatyConfigDto> treaties = new ArrayList<TreatyConfigDto>();

        public List<TreatyConfigDto> getTreaties() {
            return treaties; // 전체 특약 데이터판 반환
        }

        public void setTreaties(List<TreatyConfigDto> treaties) {
            this.treaties = treaties == null ? new ArrayList<TreatyConfigDto>() : treaties; // null 방지
        }
    }

    /** API 호출 시 전송하는 특약별 가입금액. */
    public static class TreatyJoinAmountDto {
        // 설명: 특약 코드
        // 기능: 어느 특약 금액인지 식별
        // 예시: "cd4"
        private String cd;
        // 설명: 가입금액(만원)
        // 기능: 계산 입력값
        // 예시: 5000
        private int joinAmount;

        public String getCd() {
            return cd; // 특약 코드를 반환
        }

        public void setCd(String cd) {
            this.cd = cd; // 특약 코드를 저장
        }

        public int getJoinAmount() {
            return joinAmount; // 가입금액을 반환
        }

        public void setJoinAmount(int joinAmount) {
            this.joinAmount = joinAmount; // 가입금액을 저장
        }
    }

    /** 보험료 계산 요청. */
    public static class CalculateRequestDto {
        // 설명: 화면에서 보낸 특약별 가입금액 리스트
        // 기능: 계산 엔진 입력 데이터
        // 예시: [{cd:"cd1",joinAmount:1000},{cd:"cd2",joinAmount:2000}]
        private List<TreatyJoinAmountDto> treatyJoinAmounts = new ArrayList<TreatyJoinAmountDto>();

        public List<TreatyJoinAmountDto> getTreatyJoinAmounts() {
            return treatyJoinAmounts; // 요청용 특약별 가입금액 목록 반환
        }

        public void setTreatyJoinAmounts(List<TreatyJoinAmountDto> treatyJoinAmounts) {
            this.treatyJoinAmounts = treatyJoinAmounts == null ? new ArrayList<TreatyJoinAmountDto>() : treatyJoinAmounts; // null 방지
        }
    }

    /** 계산 결과로 보여줄 보장항목/보장금액. */
    public static class CoverageAmountResultDto {
        // 설명: 결과 행의 그룹명
        private String groupName;
        // 설명: 결과 행의 보장명
        private String coverageName;
        // 설명: 결과 행의 특약명
        private String treatyName;
        // 설명: 결과 행의 특약 코드
        private String cd;
        // 설명: 결과 행의 최종 가입금액(만원)
        private int joinAmount;

        public String getGroupName() {
            return groupName; // 결과 행의 그룹명 반환
        }

        public void setGroupName(String groupName) {
            this.groupName = groupName; // 결과 행의 그룹명 저장
        }

        public String getCoverageName() {
            return coverageName; // 결과 행의 보장명 반환
        }

        public void setCoverageName(String coverageName) {
            this.coverageName = coverageName; // 결과 행의 보장명 저장
        }

        public String getTreatyName() {
            return treatyName; // 결과 행의 특약명 반환
        }

        public void setTreatyName(String treatyName) {
            this.treatyName = treatyName; // 결과 행의 특약명 저장
        }

        public String getCd() {
            return cd; // 결과 행의 코드 반환
        }

        public void setCd(String cd) {
            this.cd = cd; // 결과 행의 코드 저장
        }

        public int getJoinAmount() {
            return joinAmount; // 결과 행의 가입금액 반환
        }

        public void setJoinAmount(int joinAmount) {
            this.joinAmount = joinAmount; // 결과 행의 가입금액 저장
        }
    }

    /** 보험료 계산 응답. */
    public static class CalculateResponseDto {
        // 설명: 최종 총 가입금액(만원)
        // 기능: 화면 요약 카드 표시
        private int totalJoinAmount;
        // 설명: 계산된 월 보험료(원)
        // 기능: 화면 요약 카드 표시
        private int monthlyPremium;
        // 설명: 계산 중 보정/제약으로 발생한 안내 메시지
        // 예시: "cd5는 부모특약(cd4) 가입 후 선택 가능합니다."
        private List<String> warnings = new ArrayList<String>();
        // 설명: 서버가 최종 확정한 특약별 가입금액
        // 기능: 프론트 상태 동기화 기준
        private List<TreatyJoinAmountDto> appliedTreatyJoinAmounts = new ArrayList<TreatyJoinAmountDto>();
        // 설명: 화면에 보여줄 결과 행 목록(0원 항목 제외)
        // 기능: "보장항목 + 보장금액" 결과 리스트 렌더링
        private List<CoverageAmountResultDto> coverageResults = new ArrayList<CoverageAmountResultDto>();

        public int getTotalJoinAmount() {
            return totalJoinAmount; // 총 가입금액 반환
        }

        public void setTotalJoinAmount(int totalJoinAmount) {
            this.totalJoinAmount = totalJoinAmount; // 총 가입금액 저장
        }

        public int getMonthlyPremium() {
            return monthlyPremium; // 월보험료 반환
        }

        public void setMonthlyPremium(int monthlyPremium) {
            this.monthlyPremium = monthlyPremium; // 월보험료 저장
        }

        public List<String> getWarnings() {
            return warnings; // 경고 메시지 리스트 반환
        }

        public void setWarnings(List<String> warnings) {
            this.warnings = warnings == null ? new ArrayList<String>() : warnings; // null 방지
        }

        public List<TreatyJoinAmountDto> getAppliedTreatyJoinAmounts() {
            return appliedTreatyJoinAmounts; // 서버 확정 특약별 금액 반환
        }

        public void setAppliedTreatyJoinAmounts(List<TreatyJoinAmountDto> appliedTreatyJoinAmounts) {
            this.appliedTreatyJoinAmounts = appliedTreatyJoinAmounts == null ? new ArrayList<TreatyJoinAmountDto>() : appliedTreatyJoinAmounts; // null 방지
        }

        public List<CoverageAmountResultDto> getCoverageResults() {
            return coverageResults; // 화면 표시용 결과 행 반환
        }

        public void setCoverageResults(List<CoverageAmountResultDto> coverageResults) {
            this.coverageResults = coverageResults == null ? new ArrayList<CoverageAmountResultDto>() : coverageResults; // null 방지
        }
    }
}
