package com.bomin.todo.uwsim.service;

import com.bomin.todo.uwsim.dto.UwSimulationDto.IterationLogDto;
import com.bomin.todo.uwsim.dto.UwSimulationDto.ProcessRequestDto;
import com.bomin.todo.uwsim.dto.UwSimulationDto.ProcessResultDto;
import com.bomin.todo.uwsim.dto.UwSimulationDto.RunAllRequestDto;
import com.bomin.todo.uwsim.dto.UwSimulationDto.RunAllResponseDto;
import com.bomin.todo.uwsim.dto.UwSimulationDto.RunCaseResponseDto;
import com.bomin.todo.uwsim.dto.UwSimulationDto.TestCaseRequestDto;
import com.bomin.todo.uwsim.dto.UwSimulationDto.TreatyDesignDto;
import com.bomin.todo.uwsim.dto.UwSimulationDto.UwDataDto;
import com.bomin.todo.uwsim.dto.UwSimulationDto.UwInputDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UwSimulationService {
    private static final int MAX_REINVOKE_COUNT = 1;
    private static final int MAX_PROCESS_REINVOKE_COUNT = 2;

    /**
     * 화면이 보낸 테스트 1건을 실행한다.
     * 아이 눈높이 설명: "한 번 심사하고, 필요하면 딱 한 번만 다시 심사".
     */
    public RunCaseResponseDto runCase(TestCaseRequestDto request) {
        if (request == null) {
            RunCaseResponseDto empty = new RunCaseResponseDto();
            empty.setFinalCode("ERR_EMPTY_CASE");
            empty.setFinalMessage("테스트 케이스가 비어 있습니다.");
            empty.setTerminalReason("INPUT_ERROR");
            empty.setPassed(false);
            return empty;
        }

        UwInputDto input = copyInput(request.getUwInput());
        UwDataDto data = copyData(request.getUwData());

        RunCaseResponseDto result = new RunCaseResponseDto();
        result.setCaseId(request.getCaseId());
        result.setCaseType(request.getCaseType());
        result.setTitle(request.getTitle());
        result.setExpectedFinalCode(request.getExpectedFinalCode());

        List<IterationLogDto> logs = new ArrayList<IterationLogDto>();

        // 1차 심사
        JudgeResult first = judge(input, data);
        String firstAction = selectAction(first.messageCode, input);
        logs.add(buildLog(1, first, firstAction, input));

        if (first.terminal || firstAction == null) {
            applyFinal(result, first.messageCode, first.messageText, "TERMINAL", input, logs);
            result.setPassed(matchExpected(request.getExpectedFinalCode(), result.getFinalCode()));
            return result;
        }

        // 2차 심사(최대 1회 재호출 제한)
        applyAction(firstAction, input);
        JudgeResult second = judge(input, data);
        String secondAction = selectAction(second.messageCode, input);
        logs.add(buildLog(2, second, secondAction, input));

        if (!second.terminal && secondAction != null && MAX_REINVOKE_COUNT == 1) {
            applyFinal(result, "REINVOKE_LIMIT", "재호출은 최대 1번만 가능합니다.", "REINVOKE_LIMIT", input, logs);
            result.setPassed(matchExpected(request.getExpectedFinalCode(), result.getFinalCode()));
            return result;
        }

        applyFinal(result, second.messageCode, second.messageText, "TERMINAL", input, logs);
        result.setPassed(matchExpected(request.getExpectedFinalCode(), result.getFinalCode()));
        return result;
    }

    /**
     * 화면이 보낸 테스트 묶음을 순서대로 실행한다.
     * 아이 눈높이 설명: "문제집 10개를 하나씩 채점".
     */
    public RunAllResponseDto runAll(RunAllRequestDto request) {
        List<TestCaseRequestDto> cases = request == null ? new ArrayList<TestCaseRequestDto>() : request.getCases();
        RunAllResponseDto response = new RunAllResponseDto();
        List<RunCaseResponseDto> results = new ArrayList<RunCaseResponseDto>();

        int passCount = 0;
        int normalCount = 0;
        int exceptionCount = 0;

        int i;
        for (i = 0; i < cases.size(); i++) {
            TestCaseRequestDto c = cases.get(i);
            if ("NORMAL".equals(c.getCaseType())) {
                normalCount++;
            } else {
                exceptionCount++;
            }

            RunCaseResponseDto item = runCase(c);
            results.add(item);
            if (item.isPassed()) {
                passCount++;
            }
        }

        response.setResults(results);
        response.setTotalCount(results.size());
        response.setPassCount(passCount);
        response.setFailCount(results.size() - passCount);
        response.setNormalCount(normalCount);
        response.setExceptionCount(exceptionCount);
        return response;
    }

    /**
     * 타상품/부담보 공통 프로세스.
     * 공통 단계: treaty 제거 -> 보험료 재계산 -> UW 다시 심사 -> 안내문 생성.
     */
    public ProcessResultDto runProcess(ProcessRequestDto request,
                                       String defaultScenarioId,
                                       String defaultProcessName) {
        // 1) 입력 안전화:
        // 화면에서 값이 비어 와도 기본값으로 채워서 계산이 끊기지 않게 만든다.
        UwInputDto input = copyInput(request == null ? null : request.getUwInput());
        UwDataDto data = copyData(request == null ? null : request.getUwData());

        // 2) 실제 전산심사 모듈 흐름:
        // 상품별 입력 전처리 -> 가설 재계산 -> ERP UW -> 한도초과면 최소금액 하향 -> 재기호출
        // -> 그래도 한도초과면 제거 -> 재기호출 순서로 진행한다.
        List<IterationLogDto> logs = new ArrayList<IterationLogDto>();
        List<String> reducedTreaties = new ArrayList<String>();
        List<String> removedTreaties = new ArrayList<String>();
        UwInputDto workingInput = copyInput(input);
        ProcessStepResult firstStep = runCombinedStep(workingInput, data, 1, "INITIAL", "NONE");
        logs.add(firstStep.log);

        int beforePremium = firstStep.totalPremium;
        List<String> firstMessages = new ArrayList<String>(firstStep.judge.messageList);
        if (firstMessages.isEmpty()) {
            firstMessages.add(firstStep.judge.messageText);
        }

        ProcessStepResult finalStep = firstStep;
        int reinvokeCount = 0;

        while (needsReinvoke(finalStep.judge) && reinvokeCount < MAX_PROCESS_REINVOKE_COUNT) {
            reinvokeCount += 1;
            String action = applyUwDecision(finalStep.inputAfterPrepare, finalStep.judge, reducedTreaties, removedTreaties);
            finalStep = runCombinedStep(finalStep.inputAfterPrepare, data, reinvokeCount + 1, "REINVOKE", action);
            logs.add(finalStep.log);
        }

        if (needsReinvoke(finalStep.judge)) {
            finalStep.judge = judge("REINVOKE_LIMIT", "재기호출은 최대 2번만 가능합니다.", true, finalStep.judge.messageList);
            finalStep.log.setResponseCode(finalStep.judge.messageCode);
            finalStep.log.setResponseMessage(finalStep.judge.messageText);
        }

        // 3) 화면 응답 조립:
        // 화면이 바로 표시할 수 있도록 경로/보험료/조정 특약/최종심사/안내문을 한 번에 채운다.
        ProcessResultDto result = new ProcessResultDto();
        result.setScenarioId(valueOrDefault(request == null ? null : request.getScenarioId(), defaultScenarioId));
        result.setProcessName(valueOrDefault(request == null ? null : request.getProcessName(), defaultProcessName));
        result.setNextPagePath("/uw-other-product");
        result.setNextProductCode("OTHER_PRODUCT_STD");
        result.setBeforePremium(beforePremium);
        result.setAfterPremium(finalStep.totalPremium);
        result.setReducedAmount(Math.max(0, beforePremium - finalStep.totalPremium));
        result.setFirstMessages(firstMessages);
        result.setReducedTreatyCodes(new ArrayList<String>(reducedTreaties));
        result.setRemovedTreatyCodes(removedTreaties);
        result.setIterationCount(logs.size());
        result.setIterations(logs);
        result.setFinalCode(finalStep.judge.messageCode);
        result.setFinalMessage(finalStep.judge.messageText);
        result.setTransferredInput(copyInput(finalStep.inputAfterPrepare));
        result.setCustomerGuideMessage(buildGuideMessage(result.getProcessName(), beforePremium, finalStep.totalPremium, reducedTreaties, removedTreaties));

        // 4) 완료:
        // 이 결과 객체를 컨트롤러가 그대로 JSON으로 내려준다.
        return result;
    }

    /** 상품별 입력 전처리 -> 가설 -> ERP UW를 한 번에 수행한다. */
    private ProcessStepResult runCombinedStep(UwInputDto sourceInput,
                                              UwDataDto data,
                                              int step,
                                              String phase,
                                              String actionApplied) {
        UwInputDto preparedInput = prepareProductInput(copyInput(sourceInput), data);
        int hypothesisPremium = calculatePremium(preparedInput, data);
        JudgeResult judge = judgeProcess(preparedInput, data);
        int totalPremium = hypothesisPremium + judge.surchargeAmount;

        IterationLogDto log = new IterationLogDto();
        log.setStep(step);
        log.setResponseCode(judge.messageCode);
        log.setResponseMessage(judge.messageText);
        log.setActionApplied(actionApplied + "@" + phase);
        log.setTreatySnapshot(new ArrayList<String>(preparedInput.getTreatyCodes()));
        log.setCoverageSnapshot(preparedInput.getCoverageAmount());
        log.setPremiumSnapshot(totalPremium);
        log.setSurchargeSnapshot(judge.surchargeAmount);
        log.setTreatyDesignSnapshot(copyTreatyDesigns(preparedInput.getTreatyDesigns()));

        ProcessStepResult result = new ProcessStepResult();
        result.inputAfterPrepare = preparedInput;
        result.hypothesisPremium = hypothesisPremium;
        result.totalPremium = totalPremium;
        result.judge = judge;
        result.log = log;
        return result;
    }

    /** ERP UW 결과상 재기호출이 필요한지 본다. */
    private boolean needsReinvoke(JudgeResult judge) {
        return judge != null
                && !judge.terminal
                && judge.limitExceededTreatyCodes != null
                && !judge.limitExceededTreatyCodes.isEmpty();
    }

    /** UW 결과를 현재 설계 입력에 반영한다. */
    private String applyUwDecision(UwInputDto input,
                                   JudgeResult judge,
                                   List<String> reducedTreaties,
                                   List<String> removedTreaties) {
        List<String> actions = new ArrayList<String>();
        for (String treatyCode : judge.limitExceededTreatyCodes) {
            TreatyDesignDto design = findTreatyDesign(input, treatyCode);
            if (design == null) {
                continue;
            }

            if (design.getJoinAmount() > design.getMinJoinAmount()) {
                design.setJoinAmount(design.getMinJoinAmount());
                if (!reducedTreaties.contains(treatyCode)) {
                    reducedTreaties.add(treatyCode);
                }
                actions.add("LOWER:" + treatyCode);
                continue;
            }

            design.setJoinAmount(0);
            input.getTreatyCodes().remove(treatyCode);
            if (!removedTreaties.contains(treatyCode)) {
                removedTreaties.add(treatyCode);
            }
            actions.add("REMOVE:" + treatyCode);
        }

        Collections.sort(input.getTreatyCodes());
        Collections.sort(reducedTreaties);
        Collections.sort(removedTreaties);
        return actions.isEmpty() ? "NONE" : String.join(",", actions);
    }

    /**
     * 전산심사 규칙을 목으로 계산한다.
     * 아이 눈높이 설명: "조건표를 차례대로 읽어서 다음 행동을 고른다".
     */
    private JudgeResult judge(UwInputDto input, UwDataDto data) {
        if (input.getAge() <= 0 || input.getAge() > 100) {
            return judge("ERR_INVALID_AGE", "나이 값이 유효하지 않습니다.", true);
        }
        if (input.getCoverageAmount() <= 0) {
            return judge("ERR_INVALID_COVERAGE", "가입금액 값이 유효하지 않습니다.", true);
        }
        if (isBlank(data.getUnderwritingStage())) {
            return judge("ERR_STAGE_REQUIRED", "심사단계가 누락되었습니다.", true);
        }

        if ("TRANSFER".equals(data.getDiseaseHistoryCode()) || "BURDEN".equals(data.getDiseaseHistoryCode())) {
            List<String> messages = new ArrayList<String>();
            if (hasTreaty(input.getTreatyCodes(), "TREATY_B")) {
                messages.add("B특약 제외 권고");
            }
            if (hasTreaty(input.getTreatyCodes(), "TREATY_CANCER")) {
                messages.add("암특약 제외 권고");
            }
            if (!messages.isEmpty()) {
                String code = "TRANSFER".equals(data.getDiseaseHistoryCode())
                        ? "MSG_TRANSFER_REVIEW_TREATY"
                        : "MSG_BURDEN_REVIEW_TREATY";
                String text = "TRANSFER".equals(data.getDiseaseHistoryCode())
                        ? "타상품 전환 전 특약 정리 필요"
                        : "부담보 심사 전 특약 정리 필요";
                return judge(code, text, false, messages);
            }
            return judge("UW_APPROVED", "재계산 완료", true);
        }

        if ("INITIAL".equals(data.getUnderwritingStage()) && !hasTreaty(input.getTreatyCodes(), "TREATY_BASE")) {
            return judge("MSG_ADD_TREATY_BASE", "기본 특약 필요", false);
        }
        if ("HIGH".equals(data.getRiskGrade()) && !hasTreaty(input.getTreatyCodes(), "TREATY_A")) {
            return judge("MSG_ADD_TREATY_A", "A 특약 필요", false);
        }
        if ("LOW".equals(data.getRiskGrade()) && hasTreaty(input.getTreatyCodes(), "TREATY_B")) {
            return judge("MSG_REMOVE_TREATY_B", "B 특약 제거", false);
        }
        if ("CRITICAL".equals(data.getDiseaseHistoryCode()) && hasTreaty(input.getTreatyCodes(), "TREATY_CANCER")) {
            return judge("MSG_REMOVE_TREATY_CANCER", "암 특약 제거", false);
        }
        if (input.getCoverageAmount() > 200000) {
            return judge("MSG_ADJUST_COVERAGE_200K", "가입금액 20만으로 조정", false);
        }

        return judge("UW_APPROVED", "심사 승인", true);
    }

    /** 실제 프로세스용 심사 규칙이다. */
    private JudgeResult judgeProcess(UwInputDto input, UwDataDto data) {
        JudgeResult validation = judge(input, data);
        if (validation.terminal && !"UW_APPROVED".equals(validation.messageCode)) {
            return validation;
        }

        List<String> limitExceededTreaties = new ArrayList<String>();
        List<String> messages = new ArrayList<String>();
        for (TreatyDesignDto design : input.getTreatyDesigns()) {
            if (design.getJoinAmount() <= 0) {
                continue;
            }

            int allowedLimit = resolveTreatyLimit(design.getTreatyCode(), data);
            if (design.getJoinAmount() > allowedLimit) {
                limitExceededTreaties.add(design.getTreatyCode());
                messages.add(design.getTreatyCode() + " 한도초과(" + design.getJoinAmount() + " > " + allowedLimit + ")");
            }
        }

        if (!limitExceededTreaties.isEmpty()) {
            JudgeResult result = judge("UW_LIMIT_EXCEEDED", "한도초과 특약 조정 필요", false, messages);
            result.limitExceededTreatyCodes = limitExceededTreaties;
            return result;
        }

        int surchargeAmount = resolveSurchargeAmount(data);
        if (surchargeAmount > 0) {
            JudgeResult result = judge("UW_APPROVED_SURCHARGE", "심사 승인(할증 적용)", true);
            result.surchargeAmount = surchargeAmount;
            return result;
        }

        return judge("UW_APPROVED", "심사 승인", true);
    }

    /** 메시지 코드에 따라 한 번에 적용할 행동 1개를 정한다. */
    private String selectAction(String messageCode, UwInputDto input) {
        if ("MSG_ADD_TREATY_BASE".equals(messageCode) && !hasTreaty(input.getTreatyCodes(), "TREATY_BASE")) {
            return "ADD:TREATY_BASE";
        }
        if ("MSG_ADD_TREATY_A".equals(messageCode) && !hasTreaty(input.getTreatyCodes(), "TREATY_A")) {
            return "ADD:TREATY_A";
        }
        if ("MSG_REMOVE_TREATY_B".equals(messageCode) && hasTreaty(input.getTreatyCodes(), "TREATY_B")) {
            return "REMOVE:TREATY_B";
        }
        if ("MSG_REMOVE_TREATY_CANCER".equals(messageCode) && hasTreaty(input.getTreatyCodes(), "TREATY_CANCER")) {
            return "REMOVE:TREATY_CANCER";
        }
        if ("MSG_ADJUST_COVERAGE_200K".equals(messageCode)) {
            return "COVERAGE:200000";
        }
        return null;
    }

    /** 선택된 행동을 입력값에 반영한다. */
    private void applyAction(String action, UwInputDto input) {
        if (action == null) {
            return;
        }
        if (action.startsWith("ADD:")) {
            String treaty = action.substring(4);
            if (!hasTreaty(input.getTreatyCodes(), treaty)) {
                input.getTreatyCodes().add(treaty);
            }
            Collections.sort(input.getTreatyCodes());
            return;
        }
        if (action.startsWith("REMOVE:")) {
            String treaty = action.substring(7);
            input.getTreatyCodes().remove(treaty);
            Collections.sort(input.getTreatyCodes());
            return;
        }
        if (action.startsWith("COVERAGE:")) {
            input.setCoverageAmount(200000);
        }
    }

    /** 전산심사 메시지 키워드를 보고 제거할 특약(treaty)을 찾는다. */
    private List<String> removeTreatiesByMessages(UwInputDto input, List<String> messages) {
        List<String> removed = new ArrayList<String>();
        Map<String, List<String>> keywordMap = treatyKeywordMap();

        for (Map.Entry<String, List<String>> entry : keywordMap.entrySet()) {
            String treatyCode = entry.getKey();
            if (!hasTreaty(input.getTreatyCodes(), treatyCode)) {
                continue;
            }
            if (containsAnyKeyword(messages, entry.getValue())) {
                input.getTreatyCodes().remove(treatyCode);
                removed.add(treatyCode);
            }
        }

        Collections.sort(input.getTreatyCodes());
        Collections.sort(removed);
        return removed;
    }

    /** 특약-키워드 사전. */
    private Map<String, List<String>> treatyKeywordMap() {
        Map<String, List<String>> map = new HashMap<String, List<String>>();
        map.put("TREATY_B", list("B특약", "제외 권고"));
        map.put("TREATY_CANCER", list("암특약", "제외 권고"));
        map.put("TREATY_A", list("A특약", "제외 권고"));
        return map;
    }

    /** 보험료를 단순 목 계산식으로 계산한다. */
    private int calculatePremium(UwInputDto input, UwDataDto data) {
        int premium = 35000;
        premium += input.getCoverageAmount() / 20;
        premium += agePremium(input.getAge());
        premium += treatyPremium(input);

        if ("HIGH".equals(data.getRiskGrade())) {
            premium += 12000;
        } else if ("LOW".equals(data.getRiskGrade())) {
            premium -= 4000;
        }

        if (premium < 10000) {
            premium = 10000;
        }
        return premium;
    }

    /** 나이에 따른 기본 보험료 가중치. */
    private int agePremium(int age) {
        if (age <= 20) {
            return 2000;
        }
        if (age <= 30) {
            return 5000;
        }
        if (age <= 40) {
            return 9000;
        }
        if (age <= 50) {
            return 14000;
        }
        return 22000;
    }

    /** 특약(treaty) 기준 보험료 가중치. */
    private int treatyPremium(UwInputDto input) {
        int premium = 0;
        if (input.getTreatyDesigns() != null && !input.getTreatyDesigns().isEmpty()) {
            for (TreatyDesignDto design : input.getTreatyDesigns()) {
                if (design.getJoinAmount() <= 0) {
                    continue;
                }
                premium += treatyPremiumByAmount(design.getTreatyCode(), design.getJoinAmount());
            }
            return premium;
        }
        int i;
        for (i = 0; i < input.getTreatyCodes().size(); i++) {
            premium += treatyPremiumByAmount(input.getTreatyCodes().get(i), 10_000_000);
        }
        return premium;
    }

    /** 특약별 가입금액을 반영한 가중치다. */
    private int treatyPremiumByAmount(String treatyCode, int joinAmount) {
        int amountFactor = Math.max(1, joinAmount / 10_000_000);
        if ("TREATY_BASE".equals(treatyCode)) {
            return 6000 * amountFactor;
        }
        if ("TREATY_A".equals(treatyCode)) {
            return 9000 * amountFactor;
        }
        if ("TREATY_B".equals(treatyCode)) {
            return 11000 * amountFactor;
        }
        if ("TREATY_CANCER".equals(treatyCode)) {
            return 14000 * amountFactor;
        }
        return 4000 * amountFactor;
    }

    /** 마지막 결과를 응답 DTO에 채운다. */
    private void applyFinal(RunCaseResponseDto result,
                            String finalCode,
                            String finalMessage,
                            String terminalReason,
                            UwInputDto input,
                            List<IterationLogDto> logs) {
        result.setFinalCode(finalCode);
        result.setFinalMessage(finalMessage);
        result.setTerminalReason(terminalReason);
        result.setIterations(logs);
        result.setIterationCount(logs.size());
        result.setFinalInput(copyInput(input));
    }

    /** 단계 로그 1줄을 만든다. */
    private IterationLogDto buildLog(int step, JudgeResult judge, String action, UwInputDto input) {
        IterationLogDto log = new IterationLogDto();
        log.setStep(step);
        log.setResponseCode(judge.messageCode);
        log.setResponseMessage(judge.messageText);
        log.setActionApplied(action == null ? "NONE" : action);
        log.setTreatySnapshot(new ArrayList<String>(input.getTreatyCodes()));
        log.setCoverageSnapshot(input.getCoverageAmount());
        return log;
    }

    /** 안내 문구를 만든다. */
    private String buildGuideMessage(String processName,
                                     int beforePremium,
                                     int afterPremium,
                                     List<String> reducedTreaties,
                                     List<String> removedTreaties) {
        int reduced = Math.max(0, beforePremium - afterPremium);
        if (!reducedTreaties.isEmpty() && !removedTreaties.isEmpty()) {
            return processName + " 심사로 " + reducedTreaties + " 최소금액 조정 후 " + removedTreaties + " 제외가 반영되었습니다.";
        }
        if (!reducedTreaties.isEmpty()) {
            return processName + " 심사로 " + reducedTreaties + " 가입금액을 최소금액으로 조정했습니다.";
        }
        if (reduced > 0) {
            return processName + " 특약 조정(" + removedTreaties + ")으로 월 보험료가 " + reduced + "원 줄었습니다.";
        }
        return processName + " 기준으로 보험료 변동은 없습니다.";
    }

    /** 입력 DTO를 안전하게 복사한다. */
    private UwInputDto copyInput(UwInputDto source) {
        UwInputDto copied = new UwInputDto();
        if (source == null) {
            copied.setContractId("C-DEFAULT");
            copied.setAge(35);
            copied.setCoverageAmount(150000);
            copied.setTreatyCodes(new ArrayList<String>());
            copied.setTreatyDesigns(defaultTreatyDesigns(copied.getTreatyCodes()));
            return copied;
        }
        copied.setContractId(source.getContractId());
        copied.setAge(source.getAge());
        copied.setCoverageAmount(source.getCoverageAmount());
        copied.setTreatyCodes(new ArrayList<String>(source.getTreatyCodes()));
        copied.setTreatyDesigns(copyTreatyDesigns(source.getTreatyDesigns()));
        if (copied.getTreatyDesigns().isEmpty()) {
            copied.setTreatyDesigns(defaultTreatyDesigns(copied.getTreatyCodes()));
        }
        Collections.sort(copied.getTreatyCodes());
        return copied;
    }

    /** 부가 DTO를 안전하게 복사한다. */
    private UwDataDto copyData(UwDataDto source) {
        UwDataDto copied = new UwDataDto();
        if (source == null) {
            copied.setRiskGrade("MEDIUM");
            copied.setDiseaseHistoryCode("NONE");
            copied.setUnderwritingStage("REVIEW");
            return copied;
        }
        copied.setRiskGrade(valueOrDefault(source.getRiskGrade(), "MEDIUM"));
        copied.setDiseaseHistoryCode(valueOrDefault(source.getDiseaseHistoryCode(), "NONE"));
        copied.setUnderwritingStage(valueOrDefault(source.getUnderwritingStage(), "REVIEW"));
        return copied;
    }

    /** 빈 문자열이면 기본값으로 채운다. */
    private String valueOrDefault(String value, String defaultValue) {
        if (isBlank(value)) {
            return defaultValue;
        }
        return value;
    }

    /** 텍스트가 비었는지 확인한다. */
    private boolean isBlank(String value) {
        return value == null || value.trim().length() == 0;
    }

    /** 리스트에 특정 특약이 있는지 확인한다. */
    private boolean hasTreaty(List<String> treatyCodes, String treatyCode) {
        return treatyCodes != null && treatyCodes.contains(treatyCode);
    }

    /** 상품별 입력 전처리 지점이다. */
    private UwInputDto prepareProductInput(UwInputDto input, UwDataDto data) {
        if (input.getTreatyDesigns() == null) {
            input.setTreatyDesigns(new ArrayList<TreatyDesignDto>());
        }
        List<String> activeTreaties = new ArrayList<String>();
        for (TreatyDesignDto design : input.getTreatyDesigns()) {
            if (design.getMinJoinAmount() <= 0) {
                design.setMinJoinAmount(resolveDefaultMinJoinAmount(design.getTreatyCode()));
            }
            if (design.getJoinAmount() > 0) {
                activeTreaties.add(design.getTreatyCode());
            }
        }
        Collections.sort(activeTreaties);
        input.setTreatyCodes(activeTreaties);
        if (("TRANSFER".equals(data.getDiseaseHistoryCode()) || "BURDEN".equals(data.getDiseaseHistoryCode()))
                && !hasTreaty(input.getTreatyCodes(), "TREATY_BASE")) {
            TreatyDesignDto base = findTreatyDesign(input, "TREATY_BASE");
            if (base == null) {
                base = buildTreatyDesign("TREATY_BASE", 10_000_000, 10_000_000);
                input.getTreatyDesigns().add(base);
            }
            if (base.getJoinAmount() <= 0) {
                base.setJoinAmount(base.getMinJoinAmount());
            }
            activeTreaties.add("TREATY_BASE");
            Collections.sort(activeTreaties);
            input.setTreatyCodes(activeTreaties);
        }
        return input;
    }

    /** 기본 treaty design 목록을 만든다. */
    private List<TreatyDesignDto> defaultTreatyDesigns(List<String> treatyCodes) {
        List<TreatyDesignDto> designs = new ArrayList<TreatyDesignDto>();
        for (String treatyCode : treatyCodes) {
            designs.add(buildTreatyDesign(treatyCode, 10_000_000, resolveDefaultMinJoinAmount(treatyCode)));
        }
        return designs;
    }

    /** treaty design 1건을 만든다. */
    private TreatyDesignDto buildTreatyDesign(String treatyCode, int joinAmount, int minJoinAmount) {
        TreatyDesignDto design = new TreatyDesignDto();
        design.setTreatyCode(treatyCode);
        design.setJoinAmount(joinAmount);
        design.setMinJoinAmount(minJoinAmount);
        return design;
    }

    /** treaty design 복사본을 만든다. */
    private List<TreatyDesignDto> copyTreatyDesigns(List<TreatyDesignDto> source) {
        List<TreatyDesignDto> copied = new ArrayList<TreatyDesignDto>();
        if (source == null) {
            return copied;
        }
        for (TreatyDesignDto item : source) {
            if (item == null) {
                continue;
            }
            copied.add(buildTreatyDesign(item.getTreatyCode(), item.getJoinAmount(), item.getMinJoinAmount()));
        }
        return copied;
    }

    /** 특약 코드로 현재 설계 항목을 찾는다. */
    private TreatyDesignDto findTreatyDesign(UwInputDto input, String treatyCode) {
        for (TreatyDesignDto design : input.getTreatyDesigns()) {
            if (treatyCode.equals(design.getTreatyCode())) {
                return design;
            }
        }
        return null;
    }

    /** 특약별 기본 최소 가입금액이다. */
    private int resolveDefaultMinJoinAmount(String treatyCode) {
        if ("TREATY_CANCER".equals(treatyCode)) {
            return 10_000_000;
        }
        return 5_000_000;
    }

    /** ERP가 보는 특약별 허용 한도다. */
    private int resolveTreatyLimit(String treatyCode, UwDataDto data) {
        if ("TREATY_CANCER".equals(treatyCode)) {
            return "BURDEN".equals(data.getDiseaseHistoryCode()) ? 5_000_000 : 7_000_000;
        }
        if ("TREATY_B".equals(treatyCode)) {
            return 10_000_000;
        }
        if ("TREATY_A".equals(treatyCode)) {
            return 15_000_000;
        }
        if ("TREATY_BASE".equals(treatyCode)) {
            return 30_000_000;
        }
        return 10_000_000;
    }

    /** 위험등급에 따른 할증액이다. */
    private int resolveSurchargeAmount(UwDataDto data) {
        if ("HIGH".equals(data.getRiskGrade())) {
            return 12000;
        }
        if ("MEDIUM".equals(data.getRiskGrade()) && "BURDEN".equals(data.getDiseaseHistoryCode())) {
            return 5000;
        }
        return 0;
    }

    /** 메시지에 키워드가 하나라도 포함됐는지 확인한다. */
    private boolean containsAnyKeyword(List<String> messages, List<String> keywords) {
        int i;
        int j;
        for (i = 0; i < messages.size(); i++) {
            String message = messages.get(i);
            for (j = 0; j < keywords.size(); j++) {
                if (message.contains(keywords.get(j))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** varargs 값을 리스트로 만드는 작은 도우미. */
    private List<String> list(String... values) {
        List<String> items = new ArrayList<String>();
        int i;
        for (i = 0; i < values.length; i++) {
            items.add(values[i]);
        }
        return items;
    }

    /** 기대코드와 실제코드가 같으면 PASS. */
    private boolean matchExpected(String expected, String actual) {
        if (isBlank(expected)) {
            return false;
        }
        return expected.equals(actual);
    }

    /** JudgeResult를 간단히 만드는 오버로드. */
    private JudgeResult judge(String code, String text, boolean terminal) {
        List<String> messages = new ArrayList<String>();
        messages.add(text);
        return judge(code, text, terminal, messages);
    }

    /** JudgeResult를 만드는 공통 함수. */
    private JudgeResult judge(String code, String text, boolean terminal, List<String> messages) {
        JudgeResult result = new JudgeResult();
        result.messageCode = code;
        result.messageText = text;
        result.terminal = terminal;
        result.messageList = messages == null ? new ArrayList<String>() : new ArrayList<String>(messages);
        return result;
    }

    /** 서비스 내부에서만 쓰는 심사 판정 결과. */
    private static class JudgeResult {
        private String messageCode;
        private String messageText;
        private boolean terminal;
        private List<String> messageList = new ArrayList<String>();
        private List<String> limitExceededTreatyCodes = new ArrayList<String>();
        private int surchargeAmount;
    }

    /** 프로세스 1회 실행 결과를 담는 내부 객체다. */
    private static class ProcessStepResult {
        private UwInputDto inputAfterPrepare;
        private JudgeResult judge;
        private IterationLogDto log;
        private int hypothesisPremium;
        private int totalPremium;
    }
}
