package com.bomin.todo.premiumccsf.service;

import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.BoardStateDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.BootRequestDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.CcPresetDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.PlanDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.SelectCcRequestDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.SfRecalculateRequestDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.SfRecalculateResponseDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.SnapshotRowDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.TreatyDto;
import com.bomin.todo.premiumccsf.mapper.PremiumCcsfSnapshotMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PremiumCcsfService {
    private static final String SESSION_KEY = "premiumCcsfBoard";
    private static final List<Integer> AMOUNT_OPTIONS = Arrays.asList(0, 500, 1000, 1500, 2000);
    private static final List<TreatySeed> TREATY_SEEDS = Arrays.asList(
            new TreatySeed("treatyCd1", "generalCancer", "암", "일반암 진단", 1500, null),
            new TreatySeed("treatyCd2", "majorCancer", "암", "고액암 진단", 1000, "treatyCd1"),
            new TreatySeed("treatyCd3", "smallCancer", "암", "소액암 진단", 500, "treatyCd1"),
            new TreatySeed("treatyCd4", "strokeDiag", "뇌/심장", "뇌혈관 진단", 1500, null),
            new TreatySeed("treatyCd5", "heartDiag", "뇌/심장", "허혈성 심장질환", 1000, "treatyCd4"),
            new TreatySeed("treatyCd6", "surgeryMajor", "수술", "질병 수술비", 1000, null),
            new TreatySeed("treatyCd7", "careDriver", "간병", "간병인 사용", 500, null),
            new TreatySeed("treatyCd8", "hospitalDaily", "입원", "입원일당", 500, null)
    );

    private final PremiumCcsfSnapshotMapper snapshotMapper;
    private final ObjectMapper objectMapper;

    public PremiumCcsfService(PremiumCcsfSnapshotMapper snapshotMapper, ObjectMapper objectMapper) {
        this.snapshotMapper = snapshotMapper;
        this.objectMapper = objectMapper;
    }

    public BoardStateDto boot(BootRequestDto request, HttpSession session) {
        Long timestamp = request == null ? null : request.getTimestamp();
        if (timestamp != null && timestamp > 0) {
            BoardStateDto restored = sanitizeBoard(loadSnapshotBoard(timestamp));
            saveSessionBoard(session, restored);
            return restored;
        }

        List<CcPresetDto> ccPresetList = normalizeCcPresetList(request == null ? null : request.getCcPresetList());
        BoardStateDto freshBoard = createFreshBoard(ccPresetList);
        saveSessionBoard(session, freshBoard);
        return freshBoard;
    }

    public BoardStateDto selectCc(SelectCcRequestDto request, HttpSession session) {
        List<CcPresetDto> ccPresetList = normalizeCcPresetList(request == null ? null : request.getCcPresetList());
        BoardStateDto board = sanitizeBoard(loadSessionBoard(session));
        if (board == null) {
            board = createFreshBoard(ccPresetList);
        }

        Integer selectedIndex = normalizeIndex(request == null ? null : request.getSelectedCcIndex(), ccPresetList.size());
        if (selectedIndex == null) {
            saveSessionBoard(session, board);
            return board;
        }

        CcPresetDto preset = ccPresetList.get(selectedIndex);
        String planName = preset.getCcName() == null || preset.getCcName().trim().isEmpty() ? "추천 패키지 " + (selectedIndex + 1) : preset.getCcName().trim();
        String planKey = preset.getCcCode() == null || preset.getCcCode().trim().isEmpty() ? "cc-" + selectedIndex : preset.getCcCode().trim();
        board.setActiveTab("cc");
        board.setSelectedCcIndex(selectedIndex);
        board.setCcd(singletonPlanList(buildPlan("cc", planKey, planName, preset.getInputObj())));
        saveSessionBoard(session, board);
        return board;
    }

    public SfRecalculateResponseDto recalculateSf(SfRecalculateRequestDto request, HttpSession session) {
        List<CcPresetDto> ccPresetList = normalizeCcPresetList(request == null ? null : request.getCcPresetList());
        BoardStateDto board = sanitizeBoard(loadSessionBoard(session));
        if (board == null) {
            board = createFreshBoard(ccPresetList);
        }

        board.setActiveTab("sf");
        board.setAmountOptions(new ArrayList<Integer>(AMOUNT_OPTIONS));
        board.setSfd(singletonPlanList(buildPlan("sf", "sf-custom", "셀프 패키지", request == null ? null : request.getInputObj())));

        long savedTimestamp = System.currentTimeMillis();
        saveSessionBoard(session, board);
        saveSnapshotBoard(board, savedTimestamp);

        SfRecalculateResponseDto response = new SfRecalculateResponseDto();
        response.setActiveTab(board.getActiveTab());
        response.setSelectedCcIndex(board.getSelectedCcIndex());
        response.setSfd(board.getSfd());
        response.setSavedTimestamp(savedTimestamp);
        return response;
    }

    private BoardStateDto createFreshBoard(List<CcPresetDto> ccPresetList) {
        BoardStateDto board = new BoardStateDto();
        board.setActiveTab("cc");
        board.setAmountOptions(new ArrayList<Integer>(AMOUNT_OPTIONS));

        PlanDto defaultCcPlan = buildPlan("cc", "cc-default", "기본 설계", null);
        Integer selectedCcIndex = findMatchingPresetIndex(defaultCcPlan.getInputObj(), ccPresetList);
        if (selectedCcIndex != null) {
            CcPresetDto matchedPreset = ccPresetList.get(selectedCcIndex);
            String matchedPlanName = matchedPreset.getCcName() == null || matchedPreset.getCcName().trim().isEmpty() ? "추천 패키지 " + (selectedCcIndex + 1) : matchedPreset.getCcName().trim();
            String matchedPlanKey = matchedPreset.getCcCode() == null || matchedPreset.getCcCode().trim().isEmpty() ? "cc-" + selectedCcIndex : matchedPreset.getCcCode().trim();
            defaultCcPlan = buildPlan("cc", matchedPlanKey, matchedPlanName, matchedPreset.getInputObj());
        }

        board.setSelectedCcIndex(selectedCcIndex);
        board.setCcd(singletonPlanList(defaultCcPlan));
        board.setSfd(singletonPlanList(buildPlan("sf", "sf-default", "셀프 패키지", defaultCcPlan.getInputObj())));
        return board;
    }

    private PlanDto buildPlan(String planType, String planKey, String planName, Map<String, Object> rawInputObj) {
        Map<String, Integer> normalizedInput = normalizeInputObj(rawInputObj);
        List<TreatyDto> treatyList = buildTreatyList(normalizedInput);
        int totalJoinAmount = 0;
        int activeGroupCount = 0;
        Map<String, Boolean> groupEnabledMap = new LinkedHashMap<String, Boolean>();
        for (TreatyDto treaty : treatyList) {
            totalJoinAmount += treaty.getJoinAmount();
            if (treaty.getJoinAmount() > 0) {
                groupEnabledMap.put(treaty.getGroupName(), true);
            } else if (!groupEnabledMap.containsKey(treaty.getGroupName())) {
                groupEnabledMap.put(treaty.getGroupName(), false);
            }
        }
        for (Boolean enabled : groupEnabledMap.values()) {
            if (Boolean.TRUE.equals(enabled)) {
                activeGroupCount += 1;
            }
        }

        int monthlyPremium = (totalJoinAmount * 42) + (activeGroupCount * 1800);
        int discountedPremium = Math.max(0, monthlyPremium - (activeGroupCount * 350));

        PlanDto plan = new PlanDto();
        plan.setPlanType(planType);
        plan.setPlanKey(planKey);
        plan.setPlanName(planName);
        plan.setInputObj(toObjectMap(normalizedInput));

        Map<String, Object> premiumSummary = new LinkedHashMap<String, Object>();
        premiumSummary.put("monthlyPremium", monthlyPremium);
        premiumSummary.put("discountedPremium", discountedPremium);
        premiumSummary.put("totalJoinAmount", totalJoinAmount);
        premiumSummary.put("activeGroupCount", activeGroupCount);
        premiumSummary.put("assistText", "보험료와 특약 가입금액은 변경 즉시 다시 계산됩니다.");
        plan.setPremiumSummary(premiumSummary);
        plan.setTreatyList(treatyList);
        plan.setTabCustomInfo(buildTabCustomInfo(plan, groupEnabledMap));
        return plan;
    }

    private Map<String, Object> buildTabCustomInfo(PlanDto plan, Map<String, Boolean> groupEnabledMap) {
        Map<String, Object> tabCustomInfo = new LinkedHashMap<String, Object>();

        Map<String, Object> summary = new LinkedHashMap<String, Object>();
        summary.put("title", "보험료 계산 결과");
        summary.put("monthlyPremium", plan.getPremiumSummary().get("monthlyPremium"));
        summary.put("discountedPremium", plan.getPremiumSummary().get("discountedPremium"));
        summary.put("totalJoinAmount", plan.getPremiumSummary().get("totalJoinAmount"));
        summary.put("assistText", plan.getPremiumSummary().get("assistText"));
        tabCustomInfo.put("summary", summary);
        tabCustomInfo.put("packages", new ArrayList<Object>());

        Map<String, List<TreatyDto>> treatyByGroup = new LinkedHashMap<String, List<TreatyDto>>();
        for (TreatyDto treaty : plan.getTreatyList()) {
            if (!treatyByGroup.containsKey(treaty.getGroupName())) {
                treatyByGroup.put(treaty.getGroupName(), new ArrayList<TreatyDto>());
            }
            treatyByGroup.get(treaty.getGroupName()).add(treaty);
        }

        List<Map<String, Object>> sections = new ArrayList<Map<String, Object>>();
        for (Map.Entry<String, List<TreatyDto>> entry : treatyByGroup.entrySet()) {
            String groupName = entry.getKey();
            Map<String, Object> section = new LinkedHashMap<String, Object>();
            section.put("sectionKey", groupName);
            section.put("title", groupName);
            section.put("enabled", Boolean.TRUE.equals(groupEnabledMap.get(groupName)));

            List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
            for (TreatyDto treaty : entry.getValue()) {
                Map<String, Object> item = new LinkedHashMap<String, Object>();
                item.put("key", treaty.getTreatyCd());
                item.put("cd", treaty.getTreatyCd());
                item.put("title", treaty.getDisplayName());
                item.put("description", treaty.getTreatyName());
                item.put("controlType", "select");
                item.put("value", treaty.getJoinAmount());
                item.put("disabled", false);
                item.put("options", buildOptions());
                items.add(item);
            }
            section.put("items", items);
            sections.add(section);
        }

        tabCustomInfo.put("sections", sections);
        return tabCustomInfo;
    }

    private List<Map<String, Object>> buildOptions() {
        List<Map<String, Object>> options = new ArrayList<Map<String, Object>>();
        for (Integer amount : AMOUNT_OPTIONS) {
            Map<String, Object> option = new LinkedHashMap<String, Object>();
            option.put("label", amount <= 0 ? "미가입" : amount + "만원");
            option.put("value", amount);
            options.add(option);
        }
        return options;
    }

    private List<TreatyDto> buildTreatyList(Map<String, Integer> normalizedInput) {
        List<TreatyDto> treatyList = new ArrayList<TreatyDto>();
        for (TreatySeed seed : TREATY_SEEDS) {
            TreatyDto treaty = new TreatyDto();
            treaty.setTreatyCd(seed.treatyCd);
            treaty.setTreatyName(seed.treatyName);
            treaty.setGroupName(seed.groupName);
            treaty.setDisplayName(seed.displayName);
            treaty.setDefaultJoinAmount(seed.defaultJoinAmount);
            treaty.setSelectableJoinAmounts(new ArrayList<Integer>(AMOUNT_OPTIONS));
            treaty.setParentTreatyCd(seed.parentTreatyCd);
            treaty.setJoinAmount(normalizedInput.containsKey(seed.treatyCd) ? normalizedInput.get(seed.treatyCd) : seed.defaultJoinAmount);
            treatyList.add(treaty);
        }
        return treatyList;
    }

    private Map<String, Integer> normalizeInputObj(Map<String, Object> rawInputObj) {
        Map<String, Integer> normalized = new LinkedHashMap<String, Integer>();
        for (TreatySeed seed : TREATY_SEEDS) {
            normalized.put(seed.treatyCd, seed.defaultJoinAmount);
        }

        if (rawInputObj != null) {
            for (TreatySeed seed : TREATY_SEEDS) {
                if (!rawInputObj.containsKey(seed.treatyCd)) {
                    continue;
                }
                normalized.put(seed.treatyCd, normalizeAmount(parseAmount(rawInputObj.get(seed.treatyCd))));
            }
        }

        for (TreatySeed seed : TREATY_SEEDS) {
            if (seed.parentTreatyCd == null) {
                continue;
            }
            int parentAmount = normalized.containsKey(seed.parentTreatyCd) ? normalized.get(seed.parentTreatyCd) : 0;
            if (parentAmount <= 0) {
                normalized.put(seed.treatyCd, 0);
            }
        }
        return normalized;
    }

    private int normalizeAmount(int requestedAmount) {
        int normalized = AMOUNT_OPTIONS.get(0);
        for (Integer option : AMOUNT_OPTIONS) {
            if (option <= requestedAmount) {
                normalized = option;
            }
        }
        return normalized;
    }

    private int parseAmount(Object value) {
        if (value instanceof Number number) {
            return Math.max(0, number.intValue());
        }
        if (value instanceof String raw) {
            try {
                return Math.max(0, Integer.parseInt(raw.trim()));
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }

    private List<CcPresetDto> normalizeCcPresetList(List<CcPresetDto> source) {
        List<CcPresetDto> presets = new ArrayList<CcPresetDto>();
        if (source != null) {
            for (int index = 0; index < source.size(); index++) {
                CcPresetDto raw = source.get(index);
                if (raw == null) {
                    continue;
                }
                CcPresetDto preset = new CcPresetDto();
                preset.setCcCode(raw.getCcCode());
                preset.setCcName(raw.getCcName());
                preset.setBadge(raw.getBadge());
                preset.setInputObj(raw.getInputObj());
                presets.add(preset);
            }
        }
        if (!presets.isEmpty()) {
            return presets;
        }

        presets.add(createFallbackPreset("cc-0", "암 든든형", 500, 500, 1000));
        presets.add(createFallbackPreset("cc-1", "표준 균형형", 1000, 1000, 1500));
        presets.add(createFallbackPreset("cc-2", "집중 보장형", 1500, 1500, 2000));
        return presets;
    }

    private Integer findMatchingPresetIndex(Map<String, Object> inputObj, List<CcPresetDto> ccPresetList) {
        Map<String, Integer> normalizedInput = normalizeInputObj(inputObj);
        for (int index = 0; index < ccPresetList.size(); index++) {
            CcPresetDto preset = ccPresetList.get(index);
            if (normalizeInputObj(preset.getInputObj()).equals(normalizedInput)) {
                return index;
            }
        }
        return null;
    }

    private CcPresetDto createFallbackPreset(String ccCode, String ccName, int cancerAmount, int assistAmount, int brainAmount) {
        CcPresetDto preset = new CcPresetDto();
        preset.setCcCode(ccCode);
        preset.setCcName(ccName);
        preset.setBadge("추천");
        Map<String, Object> inputObj = new LinkedHashMap<String, Object>();
        inputObj.put("treatyCd1", cancerAmount);
        inputObj.put("treatyCd2", cancerAmount);
        inputObj.put("treatyCd3", cancerAmount);
        inputObj.put("treatyCd4", brainAmount);
        inputObj.put("treatyCd6", assistAmount);
        preset.setInputObj(inputObj);
        return preset;
    }

    private BoardStateDto loadSessionBoard(HttpSession session) {
        Object raw = session.getAttribute(SESSION_KEY);
        if (!(raw instanceof String json) || json.trim().isEmpty()) {
            return null;
        }
        try {
            return sanitizeBoard(objectMapper.readValue(json, BoardStateDto.class));
        } catch (Exception ignored) {
            return null;
        }
    }

    private void saveSessionBoard(HttpSession session, BoardStateDto board) {
        try {
            session.setAttribute(SESSION_KEY, objectMapper.writeValueAsString(board));
        } catch (Exception e) {
            throw new IllegalStateException("CC/SF 세션 저장에 실패했습니다.", e);
        }
    }

    private BoardStateDto loadSnapshotBoard(long timestamp) {
        SnapshotRowDto snapshot = snapshotMapper.findByTimestamp(timestamp);
        if (snapshot == null || snapshot.getPayloadJson() == null || snapshot.getPayloadJson().trim().isEmpty()) {
            throw new IllegalArgumentException("해당 timestamp 상태를 찾을 수 없습니다.");
        }
        try {
            return sanitizeBoard(objectMapper.readValue(snapshot.getPayloadJson(), BoardStateDto.class));
        } catch (Exception e) {
            throw new IllegalArgumentException("CC/SF snapshot 복원에 실패했습니다.", e);
        }
    }

    private void saveSnapshotBoard(BoardStateDto board, long timestamp) {
        try {
            SnapshotRowDto snapshot = new SnapshotRowDto();
            snapshot.setTimestamp(timestamp);
            snapshot.setPayloadJson(objectMapper.writeValueAsString(board));
            snapshotMapper.insert(snapshot);
        } catch (Exception e) {
            throw new IllegalStateException("CC/SF snapshot 저장에 실패했습니다.", e);
        }
    }

    private BoardStateDto sanitizeBoard(BoardStateDto board) {
        if (board == null) {
            return null;
        }
        board.setActiveTab("sf".equals(board.getActiveTab()) ? "sf" : "cc");
        board.setAmountOptions(new ArrayList<Integer>(AMOUNT_OPTIONS));
        board.setCcd(sanitizePlanList(board.getCcd()));
        board.setSfd(sanitizePlanList(board.getSfd()));
        board.setSelectedCcIndex(normalizeIndex(board.getSelectedCcIndex(), 3));
        return board;
    }

    private List<PlanDto> sanitizePlanList(List<PlanDto> source) {
        if (source == null || source.isEmpty()) {
            return new ArrayList<PlanDto>();
        }
        return singletonPlanList(source.get(0));
    }

    private List<PlanDto> singletonPlanList(PlanDto plan) {
        List<PlanDto> list = new ArrayList<PlanDto>();
        if (plan != null) {
            list.add(plan);
        }
        return list;
    }

    private Integer normalizeIndex(Integer candidate, int size) {
        if (size <= 0 || candidate == null || candidate < 0) {
            return null;
        }
        if (candidate >= size) {
            return size - 1;
        }
        return candidate;
    }

    private Map<String, Object> toObjectMap(Map<String, Integer> source) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        List<String> keys = new ArrayList<String>(source.keySet());
        Collections.sort(keys);
        for (String key : keys) {
            map.put(key, source.get(key));
        }
        return map;
    }

    private static final class TreatySeed {
        private final String treatyCd;
        private final String treatyName;
        private final String groupName;
        private final String displayName;
        private final int defaultJoinAmount;
        private final String parentTreatyCd;

        private TreatySeed(String treatyCd,
                           String treatyName,
                           String groupName,
                           String displayName,
                           int defaultJoinAmount,
                           String parentTreatyCd) {
            this.treatyCd = treatyCd;
            this.treatyName = treatyName;
            this.groupName = groupName;
            this.displayName = displayName;
            this.defaultJoinAmount = defaultJoinAmount;
            this.parentTreatyCd = parentTreatyCd;
        }
    }
}
