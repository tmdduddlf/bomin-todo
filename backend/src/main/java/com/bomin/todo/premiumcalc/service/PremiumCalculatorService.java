package com.bomin.todo.premiumcalc.service;

import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.CalculateRequestDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.CalculateResponseDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.ConfigResponseDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.CoverageAmountResultDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.RecommendationResponseDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.RecommendationResultDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.TreatyConfigDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.TreatyJoinAmountDto;
import com.bomin.todo.premiumcalc.mapper.PremiumCalcInputSnapshotMapper;
import com.bomin.todo.premiumcalc.model.PremiumCalcInputSnapshot;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PremiumCalculatorService {
    private static final String SESSION_KEY_RECOMMENDATION_BUNDLE = "premiumCalcRecommendationBundle";
    private static final String DEFAULT_DESIGN_INPUT_KEY = "default-design-key";
    private static final List<PackRule> PACK_RULES = List.of(
            new PackRule(0, "LIGHT", "라이트팩", 1000),
            new PackRule(1, "STANDARD", "스탠다드팩", 3000),
            new PackRule(2, "PREMIUM", "프리미엄팩", 5000)
    );

    private final PremiumCalcInputSnapshotMapper snapshotMapper;
    private final ObjectMapper objectMapper;

    public PremiumCalculatorService(PremiumCalcInputSnapshotMapper snapshotMapper,
                                    ObjectMapper objectMapper) {
        this.snapshotMapper = snapshotMapper;
        this.objectMapper = objectMapper;
    }

    public ConfigResponseDto loadConfig() {
        ConfigResponseDto response = new ConfigResponseDto();
        response.setTreaties(baseTreaties());
        return response;
    }

    public RecommendationResponseDto calculate(CalculateRequestDto request,
                                               HttpSession session,
                                               Long userId) {
        String rawDesignInputKey = null;
        Integer rawSelectedRecommendationIndex = null;
        List<TreatyJoinAmountDto> rawTreatyJoinAmounts = null;
        Long timestamp = null;
        if (request != null) {
            rawDesignInputKey = request.getDesignInputKey();
            rawSelectedRecommendationIndex = request.getSelectedRecommendationIndex();
            rawTreatyJoinAmounts = request.getTreatyJoinAmounts();
            timestamp = request.getTimestamp();
        }

        // 설명: 화면 요청값(designInputKey)을 서버 표준값으로 정규화한다.
        String designInputKey = normalizeDesignInputKey(rawDesignInputKey);
        // 설명: 화면 요청값(selectedRecommendationIndex)을 0~2 범위로 정규화한다.
        int selectedRecommendationIndex = normalizeRecommendationIndex(rawSelectedRecommendationIndex);
        // 설명: 화면 요청값(treatyJoinAmounts)을 그대로 복사/정제해서 사용한다.
        List<TreatyJoinAmountDto> treatyJoinAmounts = copyJoinAmounts(rawTreatyJoinAmounts);
        // 설명: calculationMode 표식으로 계산 경로를 결정한다.
        CalculationMode calculationMode = resolveCalculationMode(request, treatyJoinAmounts, timestamp);

        if (calculationMode == CalculationMode.TEMPLATE) {
            return calculateTemplate(designInputKey, selectedRecommendationIndex, session, userId);
        }

        if (calculationMode == CalculationMode.COMPOUND) {
            return calculateCompound(designInputKey, selectedRecommendationIndex, treatyJoinAmounts, timestamp, session, userId);
        }

        return calculateSingleMode(designInputKey, selectedRecommendationIndex, treatyJoinAmounts, session, userId);
    }

    private RecommendationResponseDto calculateTemplate(String designInputKey,
                                                        int selectedRecommendationIndex,
                                                        HttpSession session,
                                                        Long userId) {
        // 설명: TEMPLATE는 무조건 기본 정의 금액 3팩을 새로 계산한다.
        RecommendationResponseDto recommendationBoard = createDefaultRecommendationBoard(designInputKey, userId);
        recommendationBoard.setSelectedRecommendationIndex(selectedRecommendationIndex);
        saveRecommendationBoardToSession(session, recommendationBoard);
        return recommendationBoard;
    }

    private RecommendationResponseDto calculateSingleMode(String designInputKey,
                                                          int selectedRecommendationIndex,
                                                          List<TreatyJoinAmountDto> treatyJoinAmounts,
                                                          HttpSession session,
                                                          Long userId) {
        // 설명: SINGLE은 세션 3팩을 기준으로 선택된 1팩만 재계산/교체한다.
        RecommendationResponseDto recommendationBoard = loadRecommendationBoardFromSession(session);
        if (isRecommendationBoardInvalid(recommendationBoard, designInputKey)) {
            recommendationBoard = createDefaultRecommendationBoard(designInputKey, userId);
        }
        recommendationBoard.setSelectedRecommendationIndex(selectedRecommendationIndex);

        if (!treatyJoinAmounts.isEmpty()) {
            RecommendationResultDto recalculatedRecommendation = buildRecommendationResult(
                    PACK_RULES.get(selectedRecommendationIndex),
                    treatyJoinAmounts,
                    userId,
                    designInputKey,
                    System.currentTimeMillis(),
                    true
            );
            recommendationBoard.getRecommendationResults().set(selectedRecommendationIndex, recalculatedRecommendation);
        }

        saveRecommendationBoardToSession(session, recommendationBoard);
        return recommendationBoard;
    }

    private RecommendationResponseDto calculateCompound(String designInputKey,
                                                        int selectedRecommendationIndex,
                                                        List<TreatyJoinAmountDto> treatyJoinAmounts,
                                                        Long timestamp,
                                                        HttpSession session,
                                                        Long userId) {
        // 설명: COMPOUND는 "특정 입력 1개 + 기본 2팩" 조합으로 결과를 구성한다.
        if (timestamp != null && timestamp > 0) {
            return calculateByInputSnapshot(timestamp, session, userId);
        }

        RecommendationResponseDto recommendationBoard = createDefaultRecommendationBoard(designInputKey, userId);
        recommendationBoard.setSelectedRecommendationIndex(selectedRecommendationIndex);

        if (!treatyJoinAmounts.isEmpty()) {
            RecommendationResultDto recalculatedRecommendation = buildRecommendationResult(
                    PACK_RULES.get(selectedRecommendationIndex),
                    treatyJoinAmounts,
                    userId,
                    designInputKey,
                    System.currentTimeMillis(),
                    true
            );
            recommendationBoard.getRecommendationResults().set(selectedRecommendationIndex, recalculatedRecommendation);
        }

        saveRecommendationBoardToSession(session, recommendationBoard);
        return recommendationBoard;
    }

    public RecommendationResponseDto calculateByInputSnapshot(long inputTimestamp,
                                                              HttpSession session,
                                                              Long userId) {
        // 설명: 공유 링크는 timestamp만 전달받고, timestamp 기준으로 스냅샷을 조회한다.
        PremiumCalcInputSnapshot snapshot = snapshotMapper.findByTimestamp(inputTimestamp);
        if (snapshot == null) {
            throw new IllegalArgumentException("해당 timestamp 입력을 찾을 수 없습니다.");
        }

        // 설명: designInputKey는 링크가 아니라 스냅샷 데이터 자체에서 복원한다.
        String designInputKey = normalizeDesignInputKey(snapshot.getDesignInputKey());
        // 설명: 스냅샷에 저장된 selectedRecommendationIndex/treatyJoinAmounts를 복원한다.
        int selectedRecommendationIndex = normalizeRecommendationIndex(snapshot.getRecommendationIndex());
        List<TreatyJoinAmountDto> restoredTreatyJoinAmounts = readJoinAmounts(snapshot.getPayloadJson());

        // 설명: 기본 3팩을 만든 뒤, 복원 대상 인덱스 1개만 스냅샷 입력으로 교체 계산한다.
        RecommendationResponseDto recommendationBoard = createDefaultRecommendationBoard(designInputKey, userId);
        RecommendationResultDto restoredRecommendation = buildRecommendationResult(
                PACK_RULES.get(selectedRecommendationIndex),
                restoredTreatyJoinAmounts,
                userId,
                designInputKey,
                snapshot.getInputTimestamp(),
                false
        );
        recommendationBoard.setSelectedRecommendationIndex(selectedRecommendationIndex);
        recommendationBoard.getRecommendationResults().set(selectedRecommendationIndex, restoredRecommendation);

        saveRecommendationBoardToSession(session, recommendationBoard);
        return recommendationBoard;
    }

    private CalculationMode resolveCalculationMode(CalculateRequestDto request,
                                                   List<TreatyJoinAmountDto> treatyJoinAmounts,
                                                   Long timestamp) {
        String rawCalculationMode = null;
        if (request != null) {
            rawCalculationMode = request.getCalculationMode();
        }

        // 설명: 화면에서 넘어온 모드값 우선 사용
        CalculationMode requestedMode = parseCalculationMode(rawCalculationMode);
        if (requestedMode != null) {
            return requestedMode;
        }

        // 설명: 기존 클라이언트 호환 - restoreByTimestamp 플래그는 COMPOUND로 매핑한다.
        if (request != null
                && Boolean.TRUE.equals(request.getRestoreByTimestamp())
                && timestamp != null
                && timestamp > 0) {
            return CalculationMode.COMPOUND;
        }

        // 설명: 모드 미지정이면 입력 유무로 자동 분기한다.
        if (treatyJoinAmounts.isEmpty()) {
            return CalculationMode.TEMPLATE;
        }
        return CalculationMode.SINGLE;
    }

    private CalculationMode parseCalculationMode(String rawMode) {
        if (rawMode == null || rawMode.trim().isEmpty()) {
            return null;
        }
        try {
            return CalculationMode.valueOf(rawMode.trim().toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private RecommendationResponseDto createDefaultRecommendationBoard(String designInputKey, Long userId) {
        // 설명: 추천설계 3팩을 담는 기본 데이터판 생성.
        RecommendationResponseDto recommendationBoard = new RecommendationResponseDto();
        recommendationBoard.setDesignInputKey(designInputKey);
        recommendationBoard.setSelectedRecommendationIndex(0);

        List<RecommendationResultDto> rows = new ArrayList<RecommendationResultDto>();
        int index;
        for (index = 0; index < PACK_RULES.size(); index++) {
            PackRule rule = PACK_RULES.get(index);
            long timestamp = System.currentTimeMillis() + index;
            rows.add(buildRecommendationResult(
                    rule,
                    buildUniformJoinAmounts(rule.packJoinAmount),
                    userId,
                    designInputKey,
                    timestamp,
                    true
            ));
        }
        recommendationBoard.setRecommendationResults(rows);
        return recommendationBoard;
    }

    private RecommendationResultDto buildRecommendationResult(PackRule rule,
                                                              List<TreatyJoinAmountDto> joinAmounts,
                                                              Long userId,
                                                              String designInputKey,
                                                              long inputTimestamp,
                                                              boolean storeInputSnapshot) {
        CalculateResponseDto calc = calculateSingle(joinAmounts);
        RecommendationResultDto result = new RecommendationResultDto();
        copyCalculateFields(calc, result);
        result.setRecommendationIndex(rule.index);
        result.setRecommendationCode(rule.code);
        result.setRecommendationName(rule.name);
        result.setInputTimestamp(inputTimestamp);
        result.setCalculatedTimestamp(System.currentTimeMillis());
        result.setInputTreatyJoinAmounts(copyJoinAmounts(joinAmounts));

        if (storeInputSnapshot) {
            writeInputSnapshot(userId, designInputKey, rule.index, inputTimestamp, joinAmounts);
        }
        return result;
    }

    private void copyCalculateFields(CalculateResponseDto source, RecommendationResultDto target) {
        target.setTotalJoinAmount(source.getTotalJoinAmount());
        target.setMonthlyPremium(source.getMonthlyPremium());
        target.setWarnings(source.getWarnings());
        target.setAppliedTreatyJoinAmounts(source.getAppliedTreatyJoinAmounts());
        target.setCoverageResults(source.getCoverageResults());
        target.setTreaties(source.getTreaties());
    }

    private void writeInputSnapshot(Long userId,
                                    String designInputKey,
                                    int recommendationIndex,
                                    long inputTimestamp,
                                    List<TreatyJoinAmountDto> joinAmounts) {
        try {
            PremiumCalcInputSnapshot row = new PremiumCalcInputSnapshot();
            row.setUserId(userId);
            row.setDesignInputKey(designInputKey);
            row.setInputTimestamp(inputTimestamp);
            row.setRecommendationIndex(recommendationIndex);
            row.setPayloadJson(objectMapper.writeValueAsString(copyJoinAmounts(joinAmounts)));
            snapshotMapper.insert(row);
        } catch (Exception e) {
            throw new IllegalStateException("입력 스냅샷 저장 중 오류가 발생했습니다.", e);
        }
    }

    private List<TreatyJoinAmountDto> readJoinAmounts(String payloadJson) {
        if (payloadJson == null || payloadJson.trim().isEmpty()) {
            return new ArrayList<TreatyJoinAmountDto>();
        }
        try {
            List<TreatyJoinAmountDto> parsed = objectMapper.readValue(payloadJson, new TypeReference<List<TreatyJoinAmountDto>>() {
            });
            return copyJoinAmounts(parsed);
        } catch (Exception e) {
            throw new IllegalArgumentException("입력 스냅샷 파싱에 실패했습니다.", e);
        }
    }

    private RecommendationResponseDto loadRecommendationBoardFromSession(HttpSession session) {
        Object raw = session.getAttribute(SESSION_KEY_RECOMMENDATION_BUNDLE);
        if (!(raw instanceof String json) || json.trim().isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, RecommendationResponseDto.class);
        } catch (Exception ignored) {
            return null;
        }
    }

    private void saveRecommendationBoardToSession(HttpSession session, RecommendationResponseDto recommendationBoard) {
        try {
            session.setAttribute(SESSION_KEY_RECOMMENDATION_BUNDLE, objectMapper.writeValueAsString(recommendationBoard));
        } catch (Exception e) {
            throw new IllegalStateException("추천설계 세션 저장 중 오류가 발생했습니다.", e);
        }
    }

    private boolean isRecommendationBoardInvalid(RecommendationResponseDto recommendationBoard,
                                                 String designInputKey) {
        // 설명: 세션 데이터판 자체가 없으면 무효.
        if (recommendationBoard == null) {
            return true;
        }
        // 설명: 화면에서 요청한 designInputKey와 세션값이 다르면 다른 설계흐름이므로 무효.
        if (!designInputKey.equals(recommendationBoard.getDesignInputKey())) {
            return true;
        }
        // 설명: 추천설계 결과 개수는 항상 3개여야 하므로 개수가 다르면 무효.
        return recommendationBoard.getRecommendationResults().size() != PACK_RULES.size();
    }

    private int normalizeRecommendationIndex(Integer candidate) {
        if (candidate == null) {
            return 0;
        }
        if (candidate < 0) {
            return 0;
        }
        if (candidate >= PACK_RULES.size()) {
            return PACK_RULES.size() - 1;
        }
        return candidate;
    }

    private String normalizeDesignInputKey(String candidate) {
        if (candidate == null || candidate.trim().isEmpty()) {
            return DEFAULT_DESIGN_INPUT_KEY;
        }
        return candidate.trim();
    }

    private List<TreatyJoinAmountDto> buildUniformJoinAmounts(int joinAmount) {
        List<TreatyJoinAmountDto> rows = new ArrayList<TreatyJoinAmountDto>();
        List<TreatyConfigDto> base = baseTreaties();
        int index;
        for (index = 0; index < base.size(); index++) {
            TreatyJoinAmountDto row = new TreatyJoinAmountDto();
            row.setCd(base.get(index).getCd());
            row.setJoinAmount(joinAmount);
            rows.add(row);
        }
        return rows;
    }

    private List<TreatyJoinAmountDto> copyJoinAmounts(List<TreatyJoinAmountDto> source) {
        List<TreatyJoinAmountDto> copied = new ArrayList<TreatyJoinAmountDto>();
        if (source == null) {
            return copied;
        }
        int index;
        for (index = 0; index < source.size(); index++) {
            TreatyJoinAmountDto from = source.get(index);
            if (from == null || from.getCd() == null || from.getCd().trim().isEmpty()) {
                continue;
            }
            TreatyJoinAmountDto to = new TreatyJoinAmountDto();
            to.setCd(from.getCd().trim());
            to.setJoinAmount(Math.max(0, from.getJoinAmount()));
            copied.add(to);
        }
        return copied;
    }

    private CalculateResponseDto calculateSingle(List<TreatyJoinAmountDto> payload) {
        List<TreatyConfigDto> base = baseTreaties();
        Map<String, TreatyConfigDto> byCd = indexByCd(base);

        Map<String, Integer> selectedAmounts = new LinkedHashMap<String, Integer>();
        int i;
        for (i = 0; i < base.size(); i++) {
            TreatyConfigDto item = base.get(i);
            selectedAmounts.put(item.getCd(), item.getDefaultJoinAmount());
        }

        for (i = 0; i < payload.size(); i++) {
            TreatyJoinAmountDto input = payload.get(i);
            if (!byCd.containsKey(input.getCd())) {
                continue;
            }
            selectedAmounts.put(input.getCd(), Math.max(0, input.getJoinAmount()));
        }

        List<String> warnings = new ArrayList<String>();
        for (Map.Entry<String, Integer> entry : selectedAmounts.entrySet()) {
            String cd = entry.getKey();
            int amount = entry.getValue();
            TreatyConfigDto cfg = byCd.get(cd);
            int normalized = normalizeAmount(amount, cfg.getSelectableJoinAmounts());
            if (normalized != amount) {
                warnings.add(cd + "는 허용 옵션이 아니라 " + normalized + "만원으로 조정되었습니다.");
                selectedAmounts.put(cd, normalized);
            }
        }

        for (Map.Entry<String, Integer> entry : selectedAmounts.entrySet()) {
            String cd = entry.getKey();
            TreatyConfigDto cfg = byCd.get(cd);
            String parentCd = cfg.getParentCd();
            if (parentCd == null || parentCd.trim().isEmpty()) {
                continue;
            }
            int parentAmount = 0;
            if (selectedAmounts.containsKey(parentCd)) {
                parentAmount = selectedAmounts.get(parentCd);
            }
            int currentAmount = entry.getValue();
            if (parentAmount <= 0 && currentAmount > 0) {
                selectedAmounts.put(cd, 0);
                warnings.add(cd + "는 부모특약(" + parentCd + ") 가입 후 선택 가능합니다. 0만원으로 변경되었습니다.");
            }
        }

        List<TreatyJoinAmountDto> appliedSelections = new ArrayList<TreatyJoinAmountDto>();
        List<CoverageAmountResultDto> coverageResults = new ArrayList<CoverageAmountResultDto>();
        int totalJoinAmount = 0;

        for (i = 0; i < base.size(); i++) {
            TreatyConfigDto cfg = base.get(i);
            int joinAmount = selectedAmounts.get(cfg.getCd());

            TreatyJoinAmountDto selected = new TreatyJoinAmountDto();
            selected.setCd(cfg.getCd());
            selected.setJoinAmount(joinAmount);
            appliedSelections.add(selected);

            if (joinAmount > 0) {
                CoverageAmountResultDto row = new CoverageAmountResultDto();
                row.setGroupName(cfg.getGroupName());
                row.setCoverageName(cfg.getCoverageName());
                row.setTreatyName(cfg.getTreatyName());
                row.setCd(cfg.getCd());
                row.setJoinAmount(joinAmount);
                coverageResults.add(row);
            }
            totalJoinAmount += joinAmount;
        }

        CalculateResponseDto response = new CalculateResponseDto();
        response.setTotalJoinAmount(totalJoinAmount);
        response.setMonthlyPremium(calculateMonthlyPremium(totalJoinAmount));
        response.setWarnings(warnings);
        response.setAppliedTreatyJoinAmounts(appliedSelections);
        response.setCoverageResults(coverageResults);
        response.setTreaties(buildTreatiesWithJoinAmount(base, selectedAmounts));
        return response;
    }

    private List<TreatyConfigDto> buildTreatiesWithJoinAmount(List<TreatyConfigDto> base,
                                                               Map<String, Integer> selectedAmounts) {
        List<TreatyConfigDto> rows = new ArrayList<TreatyConfigDto>();
        int index;
        for (index = 0; index < base.size(); index++) {
            TreatyConfigDto source = base.get(index);
            TreatyConfigDto row = new TreatyConfigDto();
            row.setId(source.getId());
            row.setCd(source.getCd());
            row.setGroupName(source.getGroupName());
            row.setCoverageName(source.getCoverageName());
            row.setTreatyName(source.getTreatyName());
            row.setDefaultJoinAmount(source.getDefaultJoinAmount());
            row.setParentCd(source.getParentCd());
            row.setSelectableJoinAmounts(new ArrayList<Integer>(source.getSelectableJoinAmounts()));
            int joinAmount = source.getDefaultJoinAmount();
            if (selectedAmounts.containsKey(source.getCd())) {
                joinAmount = selectedAmounts.get(source.getCd());
            }
            row.setJoinAmount(joinAmount);
            rows.add(row);
        }
        return rows;
    }

    private int calculateMonthlyPremium(int totalJoinAmount) {
        return totalJoinAmount * 120;
    }

    private int normalizeAmount(int amount, List<Integer> options) {
        if (options == null || options.isEmpty()) {
            return amount;
        }
        List<Integer> sorted = new ArrayList<Integer>(options);
        Collections.sort(sorted);
        int normalized = sorted.get(0);
        int i;
        for (i = 0; i < sorted.size(); i++) {
            int option = sorted.get(i);
            if (option <= amount) {
                normalized = option;
            }
        }
        return normalized;
    }

    private Map<String, TreatyConfigDto> indexByCd(List<TreatyConfigDto> base) {
        Map<String, TreatyConfigDto> map = new LinkedHashMap<String, TreatyConfigDto>();
        int i;
        for (i = 0; i < base.size(); i++) {
            TreatyConfigDto item = base.get(i);
            map.put(item.getCd(), item);
        }
        return map;
    }

    private List<TreatyConfigDto> baseTreaties() {
        List<TreatyConfigDto> rows = new ArrayList<TreatyConfigDto>();
        rows.add(item(1, "cd1", "암그룹", "암보장1", "암특약1", 1000, null, amounts(0, 500, 1000, 1500, 2000, 3000, 5000)));
        rows.add(item(2, "cd2", "암그룹", "암보장2", "암특약2", 2000, "cd1", amounts(0, 1000, 1500, 2000, 2500, 3000, 5000)));
        rows.add(item(3, "cd3", "암그룹", "암보장3", "암특약3", 3000, "cd1", amounts(0, 1000, 2000, 3000, 4000, 5000)));
        rows.add(item(4, "cd4", "사망그룹", "사망보장1", "사망특약1", 5000, null, amounts(0, 1000, 3000, 5000, 7000, 9000)));
        rows.add(item(5, "cd5", "사망그룹", "사망보장2", "사망특약2", 5000, "cd4", amounts(0, 1000, 3000, 5000, 7000, 9000)));
        rows.add(item(6, "cd6", "사망그룹", "사망보장3", "사망특약3", 7000, "cd4", amounts(0, 1000, 3000, 5000, 7000, 9000, 12000)));
        return rows;
    }

    private TreatyConfigDto item(int id,
                                 String cd,
                                 String groupName,
                                 String coverageName,
                                 String treatyName,
                                 int defaultJoinAmount,
                                 String parentCd,
                                 List<Integer> selectableJoinAmounts) {
        TreatyConfigDto row = new TreatyConfigDto();
        row.setId(id);
        row.setCd(cd);
        row.setGroupName(groupName);
        row.setCoverageName(coverageName);
        row.setTreatyName(treatyName);
        row.setDefaultJoinAmount(defaultJoinAmount);
        row.setParentCd(parentCd);
        row.setSelectableJoinAmounts(selectableJoinAmounts);
        return row;
    }

    private List<Integer> amounts(int... values) {
        List<Integer> options = new ArrayList<Integer>();
        int i;
        for (i = 0; i < values.length; i++) {
            options.add(values[i]);
        }
        return options;
    }

    private static final class PackRule {
        private final int index;
        private final String code;
        private final String name;
        private final int packJoinAmount;

        private PackRule(int index, String code, String name, int packJoinAmount) {
            this.index = index;
            this.code = code;
            this.name = name;
            this.packJoinAmount = packJoinAmount;
        }
    }

    private enum CalculationMode {
        TEMPLATE,
        SINGLE,
        COMPOUND
    }
}
