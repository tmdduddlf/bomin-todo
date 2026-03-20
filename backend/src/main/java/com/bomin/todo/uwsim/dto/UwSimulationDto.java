package com.bomin.todo.uwsim.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * UW(전산심사) 화면과 백엔드가 주고받는 DTO 묶음.
 * 파일을 한 곳으로 모아 구조를 단순하게 유지한다.
 */
public final class UwSimulationDto {
    private UwSimulationDto() {
    }

    /** 화면에서 보내는 테스트 케이스 1건. */
    public static class TestCaseRequestDto {
        private String caseId;
        private String caseType;
        private String title;
        private String expectedFinalCode;
        private String expectedOutcome;
        private UwInputDto uwInput;
        private UwDataDto uwData;

        public String getCaseId() {
            return caseId;
        }

        public void setCaseId(String caseId) {
            this.caseId = caseId;
        }

        public String getCaseType() {
            return caseType;
        }

        public void setCaseType(String caseType) {
            this.caseType = caseType;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getExpectedFinalCode() {
            return expectedFinalCode;
        }

        public void setExpectedFinalCode(String expectedFinalCode) {
            this.expectedFinalCode = expectedFinalCode;
        }

        public String getExpectedOutcome() {
            return expectedOutcome;
        }

        public void setExpectedOutcome(String expectedOutcome) {
            this.expectedOutcome = expectedOutcome;
        }

        public UwInputDto getUwInput() {
            return uwInput;
        }

        public void setUwInput(UwInputDto uwInput) {
            this.uwInput = uwInput;
        }

        public UwDataDto getUwData() {
            return uwData;
        }

        public void setUwData(UwDataDto uwData) {
            this.uwData = uwData;
        }
    }

    /** 화면에서 여러 테스트 케이스를 한 번에 보낼 때 사용. */
    public static class RunAllRequestDto {
        private List<TestCaseRequestDto> cases = new ArrayList<TestCaseRequestDto>();

        public List<TestCaseRequestDto> getCases() {
            return cases;
        }

        public void setCases(List<TestCaseRequestDto> cases) {
            this.cases = cases == null ? new ArrayList<TestCaseRequestDto>() : cases;
        }
    }

    /** 전산심사 계산의 입력 데이터(특약은 treatyCodes로 통일). */
    public static class UwInputDto {
        private String contractId;
        private int age;
        private int coverageAmount;
        private List<String> treatyCodes = new ArrayList<String>();
        private List<TreatyDesignDto> treatyDesigns = new ArrayList<TreatyDesignDto>();

        public String getContractId() {
            return contractId;
        }

        public void setContractId(String contractId) {
            this.contractId = contractId;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public int getCoverageAmount() {
            return coverageAmount;
        }

        public void setCoverageAmount(int coverageAmount) {
            this.coverageAmount = coverageAmount;
        }

        public List<String> getTreatyCodes() {
            return treatyCodes;
        }

        public void setTreatyCodes(List<String> treatyCodes) {
            this.treatyCodes = treatyCodes == null ? new ArrayList<String>() : treatyCodes;
        }

        public List<TreatyDesignDto> getTreatyDesigns() {
            return treatyDesigns;
        }

        public void setTreatyDesigns(List<TreatyDesignDto> treatyDesigns) {
            this.treatyDesigns = treatyDesigns == null ? new ArrayList<TreatyDesignDto>() : treatyDesigns;
        }
    }

    /** 특약별 가입금액/최소금액을 함께 들고 다니는 설계 단위 DTO. */
    public static class TreatyDesignDto {
        private String treatyCode;
        private int joinAmount;
        private int minJoinAmount;

        public String getTreatyCode() {
            return treatyCode;
        }

        public void setTreatyCode(String treatyCode) {
            this.treatyCode = treatyCode;
        }

        public int getJoinAmount() {
            return joinAmount;
        }

        public void setJoinAmount(int joinAmount) {
            this.joinAmount = joinAmount;
        }

        public int getMinJoinAmount() {
            return minJoinAmount;
        }

        public void setMinJoinAmount(int minJoinAmount) {
            this.minJoinAmount = minJoinAmount;
        }
    }

    /** 전산심사 부가 데이터(위험등급/질병코드/단계). */
    public static class UwDataDto {
        private String riskGrade;
        private String diseaseHistoryCode;
        private String underwritingStage;

        public String getRiskGrade() {
            return riskGrade;
        }

        public void setRiskGrade(String riskGrade) {
            this.riskGrade = riskGrade;
        }

        public String getDiseaseHistoryCode() {
            return diseaseHistoryCode;
        }

        public void setDiseaseHistoryCode(String diseaseHistoryCode) {
            this.diseaseHistoryCode = diseaseHistoryCode;
        }

        public String getUnderwritingStage() {
            return underwritingStage;
        }

        public void setUnderwritingStage(String underwritingStage) {
            this.underwritingStage = underwritingStage;
        }
    }

    /** 반복 단계별 로그(화면 디버깅용). */
    public static class IterationLogDto {
        private int step;
        private String responseCode;
        private String responseMessage;
        private String actionApplied;
        private List<String> treatySnapshot = new ArrayList<String>();
        private int coverageSnapshot;
        private int premiumSnapshot;
        private int surchargeSnapshot;
        private List<TreatyDesignDto> treatyDesignSnapshot = new ArrayList<TreatyDesignDto>();

        public int getStep() {
            return step;
        }

        public void setStep(int step) {
            this.step = step;
        }

        public String getResponseCode() {
            return responseCode;
        }

        public void setResponseCode(String responseCode) {
            this.responseCode = responseCode;
        }

        public String getResponseMessage() {
            return responseMessage;
        }

        public void setResponseMessage(String responseMessage) {
            this.responseMessage = responseMessage;
        }

        public String getActionApplied() {
            return actionApplied;
        }

        public void setActionApplied(String actionApplied) {
            this.actionApplied = actionApplied;
        }

        public List<String> getTreatySnapshot() {
            return treatySnapshot;
        }

        public void setTreatySnapshot(List<String> treatySnapshot) {
            this.treatySnapshot = treatySnapshot == null ? new ArrayList<String>() : treatySnapshot;
        }

        public int getCoverageSnapshot() {
            return coverageSnapshot;
        }

        public void setCoverageSnapshot(int coverageSnapshot) {
            this.coverageSnapshot = coverageSnapshot;
        }

        public int getPremiumSnapshot() {
            return premiumSnapshot;
        }

        public void setPremiumSnapshot(int premiumSnapshot) {
            this.premiumSnapshot = premiumSnapshot;
        }

        public int getSurchargeSnapshot() {
            return surchargeSnapshot;
        }

        public void setSurchargeSnapshot(int surchargeSnapshot) {
            this.surchargeSnapshot = surchargeSnapshot;
        }

        public List<TreatyDesignDto> getTreatyDesignSnapshot() {
            return treatyDesignSnapshot;
        }

        public void setTreatyDesignSnapshot(List<TreatyDesignDto> treatyDesignSnapshot) {
            this.treatyDesignSnapshot = treatyDesignSnapshot == null ? new ArrayList<TreatyDesignDto>() : treatyDesignSnapshot;
        }
    }

    /** 단건 테스트 결과. */
    public static class RunCaseResponseDto {
        private String caseId;
        private String caseType;
        private String title;
        private String expectedFinalCode;
        private String finalCode;
        private String finalMessage;
        private String terminalReason;
        private boolean passed;
        private int iterationCount;
        private List<IterationLogDto> iterations = new ArrayList<IterationLogDto>();
        private UwInputDto finalInput;

        public String getCaseId() {
            return caseId;
        }

        public void setCaseId(String caseId) {
            this.caseId = caseId;
        }

        public String getCaseType() {
            return caseType;
        }

        public void setCaseType(String caseType) {
            this.caseType = caseType;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getExpectedFinalCode() {
            return expectedFinalCode;
        }

        public void setExpectedFinalCode(String expectedFinalCode) {
            this.expectedFinalCode = expectedFinalCode;
        }

        public String getFinalCode() {
            return finalCode;
        }

        public void setFinalCode(String finalCode) {
            this.finalCode = finalCode;
        }

        public String getFinalMessage() {
            return finalMessage;
        }

        public void setFinalMessage(String finalMessage) {
            this.finalMessage = finalMessage;
        }

        public String getTerminalReason() {
            return terminalReason;
        }

        public void setTerminalReason(String terminalReason) {
            this.terminalReason = terminalReason;
        }

        public boolean isPassed() {
            return passed;
        }

        public void setPassed(boolean passed) {
            this.passed = passed;
        }

        public int getIterationCount() {
            return iterationCount;
        }

        public void setIterationCount(int iterationCount) {
            this.iterationCount = iterationCount;
        }

        public List<IterationLogDto> getIterations() {
            return iterations;
        }

        public void setIterations(List<IterationLogDto> iterations) {
            this.iterations = iterations == null ? new ArrayList<IterationLogDto>() : iterations;
        }

        public UwInputDto getFinalInput() {
            return finalInput;
        }

        public void setFinalInput(UwInputDto finalInput) {
            this.finalInput = finalInput;
        }
    }

    /** 전체 테스트 결과 요약. */
    public static class RunAllResponseDto {
        private int totalCount;
        private int passCount;
        private int failCount;
        private int normalCount;
        private int exceptionCount;
        private List<RunCaseResponseDto> results = new ArrayList<RunCaseResponseDto>();

        public int getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(int totalCount) {
            this.totalCount = totalCount;
        }

        public int getPassCount() {
            return passCount;
        }

        public void setPassCount(int passCount) {
            this.passCount = passCount;
        }

        public int getFailCount() {
            return failCount;
        }

        public void setFailCount(int failCount) {
            this.failCount = failCount;
        }

        public int getNormalCount() {
            return normalCount;
        }

        public void setNormalCount(int normalCount) {
            this.normalCount = normalCount;
        }

        public int getExceptionCount() {
            return exceptionCount;
        }

        public void setExceptionCount(int exceptionCount) {
            this.exceptionCount = exceptionCount;
        }

        public List<RunCaseResponseDto> getResults() {
            return results;
        }

        public void setResults(List<RunCaseResponseDto> results) {
            this.results = results == null ? new ArrayList<RunCaseResponseDto>() : results;
        }
    }

    /** 타상품/부담보 공통 프로세스 실행 요청. */
    public static class ProcessRequestDto {
        private String scenarioId;
        private String processName;
        private UwInputDto uwInput;
        private UwDataDto uwData;

        public String getScenarioId() {
            return scenarioId;
        }

        public void setScenarioId(String scenarioId) {
            this.scenarioId = scenarioId;
        }

        public String getProcessName() {
            return processName;
        }

        public void setProcessName(String processName) {
            this.processName = processName;
        }

        public UwInputDto getUwInput() {
            return uwInput;
        }

        public void setUwInput(UwInputDto uwInput) {
            this.uwInput = uwInput;
        }

        public UwDataDto getUwData() {
            return uwData;
        }

        public void setUwData(UwDataDto uwData) {
            this.uwData = uwData;
        }
    }

    /** 타상품/부담보 공통 프로세스 실행 결과. */
    public static class ProcessResultDto {
        private String scenarioId;
        private String processName;
        private String nextPagePath;
        private String nextProductCode;
        private int beforePremium;
        private int afterPremium;
        private int reducedAmount;
        private String customerGuideMessage;
        private String finalCode;
        private String finalMessage;
        private List<String> firstMessages = new ArrayList<String>();
        private List<String> reducedTreatyCodes = new ArrayList<String>();
        private List<String> removedTreatyCodes = new ArrayList<String>();
        private int iterationCount;
        private List<IterationLogDto> iterations = new ArrayList<IterationLogDto>();
        private UwInputDto transferredInput;

        public String getScenarioId() {
            return scenarioId;
        }

        public void setScenarioId(String scenarioId) {
            this.scenarioId = scenarioId;
        }

        public String getProcessName() {
            return processName;
        }

        public void setProcessName(String processName) {
            this.processName = processName;
        }

        public String getNextPagePath() {
            return nextPagePath;
        }

        public void setNextPagePath(String nextPagePath) {
            this.nextPagePath = nextPagePath;
        }

        public String getNextProductCode() {
            return nextProductCode;
        }

        public void setNextProductCode(String nextProductCode) {
            this.nextProductCode = nextProductCode;
        }

        public int getBeforePremium() {
            return beforePremium;
        }

        public void setBeforePremium(int beforePremium) {
            this.beforePremium = beforePremium;
        }

        public int getAfterPremium() {
            return afterPremium;
        }

        public void setAfterPremium(int afterPremium) {
            this.afterPremium = afterPremium;
        }

        public int getReducedAmount() {
            return reducedAmount;
        }

        public void setReducedAmount(int reducedAmount) {
            this.reducedAmount = reducedAmount;
        }

        public String getCustomerGuideMessage() {
            return customerGuideMessage;
        }

        public void setCustomerGuideMessage(String customerGuideMessage) {
            this.customerGuideMessage = customerGuideMessage;
        }

        public String getFinalCode() {
            return finalCode;
        }

        public void setFinalCode(String finalCode) {
            this.finalCode = finalCode;
        }

        public String getFinalMessage() {
            return finalMessage;
        }

        public void setFinalMessage(String finalMessage) {
            this.finalMessage = finalMessage;
        }

        public List<String> getFirstMessages() {
            return firstMessages;
        }

        public void setFirstMessages(List<String> firstMessages) {
            this.firstMessages = firstMessages == null ? new ArrayList<String>() : firstMessages;
        }

        public List<String> getReducedTreatyCodes() {
            return reducedTreatyCodes;
        }

        public void setReducedTreatyCodes(List<String> reducedTreatyCodes) {
            this.reducedTreatyCodes = reducedTreatyCodes == null ? new ArrayList<String>() : reducedTreatyCodes;
        }

        public List<String> getRemovedTreatyCodes() {
            return removedTreatyCodes;
        }

        public void setRemovedTreatyCodes(List<String> removedTreatyCodes) {
            this.removedTreatyCodes = removedTreatyCodes == null ? new ArrayList<String>() : removedTreatyCodes;
        }

        public int getIterationCount() {
            return iterationCount;
        }

        public void setIterationCount(int iterationCount) {
            this.iterationCount = iterationCount;
        }

        public List<IterationLogDto> getIterations() {
            return iterations;
        }

        public void setIterations(List<IterationLogDto> iterations) {
            this.iterations = iterations == null ? new ArrayList<IterationLogDto>() : iterations;
        }

        public UwInputDto getTransferredInput() {
            return transferredInput;
        }

        public void setTransferredInput(UwInputDto transferredInput) {
            this.transferredInput = transferredInput;
        }
    }
}
