package com.bomin.todo.premiumccsf.service;

import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.CalculateRequestDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.CalculateResponseDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.PlanDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.SnapshotRowDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.TreatyDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.TreatyRequestDto;
import com.bomin.todo.premiumccsf.mapper.PremiumCcsfSnapshotMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PremiumCcsfService {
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

    public CalculateResponseDto calculate(CalculateRequestDto request) {
        CalculateRequestDto safeRequest = request == null ? new CalculateRequestDto() : request;
        String calculationPlanType = normalizePlanType(safeRequest.getPlanType());
        Map<String, Object> requestInput = switch (calculationPlanType) {
            case "compound" -> resolveCompoundInput(safeRequest);
            case "single" -> toRequestInputMap(safeRequest.getTreatyRequestList());
            default -> buildDefaultInputObj();
        };
        String selectedPackageTab = normalizeSelectedPackageTab(
                safeRequest.getSelectedPackageTab() == null ? requestInput.get("selectedPackageTab") : safeRequest.getSelectedPackageTab()
        );
        Integer selectedCcIndex = safeRequest.getSelectedCcIndex() != null
                ? normalizeSelectedCcIndex(safeRequest.getSelectedCcIndex())
                : normalizeSelectedCcIndex(requestInput.get("selectedCcIndex"));

        Map<String, Object> taggedInput = new LinkedHashMap<String, Object>(requestInput);
        taggedInput.put("selectedPackageTab", selectedPackageTab);
        taggedInput.put("selectedCcIndex", selectedCcIndex);

        PlanDto plan = buildPlan(
                calculationPlanType,
                buildPlanKey(selectedPackageTab, selectedCcIndex),
                buildPlanName(selectedPackageTab, selectedCcIndex),
                taggedInput
        );

        CalculateResponseDto response = new CalculateResponseDto();
        response.setAmountOptions(new ArrayList<Integer>(AMOUNT_OPTIONS));
        response.setPlanTabList(singletonPlanList(plan));

        if ("single".equals(calculationPlanType)) {
            long savedTimestamp = System.currentTimeMillis();
            saveSnapshotPlan(plan, savedTimestamp);
            response.setSavedTimestamp(savedTimestamp);
        }

        return response;
    }

    private Map<String, Object> resolveCompoundInput(CalculateRequestDto request) {
        Long timestamp = request == null ? null : request.getTimestamp();
        if (timestamp != null && timestamp > 0) {
            return loadSnapshotInputObj(timestamp);
        }
        Map<String, Object> requestInput = toRequestInputMap(request == null ? null : request.getTreatyRequestList());
        return requestInput.isEmpty() ? buildDefaultInputObj() : requestInput;
    }

    private PlanDto buildPlan(String calculationPlanType, String planKey, String planName, Map<String, Object> rawInputObj) {
        String selectedPackageTab = normalizeSelectedPackageTab(rawInputObj == null ? null : rawInputObj.get("selectedPackageTab"));
        Integer selectedCcIndex = normalizeSelectedCcIndex(rawInputObj == null ? null : rawInputObj.get("selectedCcIndex"));
        Map<String, Integer> normalizedInput = normalizeInputObj(rawInputObj);
        List<TreatyDto> treatyList = buildTreatyList(normalizedInput);
        Map<String, Boolean> groupEnabledMap = new LinkedHashMap<String, Boolean>();
        int totalJoinAmount = 0;
        int activeGroupCount = 0;

        for (TreatyDto treaty : treatyList) {
            totalJoinAmount += treaty.getJoinAmount();
            boolean hasPositive = treaty.getJoinAmount() > 0;
            if (hasPositive) {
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
        plan.setPlanType(calculationPlanType);
        plan.setPlanKey(planKey);
        plan.setPlanName(planName);
        plan.setInputObj(buildInputObj(normalizedInput, selectedPackageTab, selectedCcIndex));

        Map<String, Object> premiumSummary = new LinkedHashMap<String, Object>();
        premiumSummary.put("monthlyPremium", monthlyPremium);
        premiumSummary.put("discountedPremium", discountedPremium);
        premiumSummary.put("totalJoinAmount", totalJoinAmount);
        premiumSummary.put("activeGroupCount", activeGroupCount);
        premiumSummary.put("assistText", "보험료와 특약 가입금액은 변경 즉시 다시 계산됩니다.");
        plan.setPremiumSummary(premiumSummary);
        plan.setTreatyList(treatyList);
        plan.setTabCustomInfo(buildTabCustomInfo(plan, groupEnabledMap, selectedPackageTab, selectedCcIndex));
        return plan;
    }

    private Map<String, Object> buildInputObj(Map<String, Integer> normalizedInput, String selectedPackageTab, Integer selectedCcIndex) {
        Map<String, Object> inputObj = toObjectMap(normalizedInput);
        inputObj.put("selectedPackageTab", selectedPackageTab);
        inputObj.put("selectedCcIndex", selectedCcIndex);
        return inputObj;
    }

    private Map<String, Object> buildTabCustomInfo(PlanDto plan,
                                                   Map<String, Boolean> groupEnabledMap,
                                                   String selectedPackageTab,
                                                   Integer selectedCcIndex) {
        Map<String, Object> tabCustomInfo = new LinkedHashMap<String, Object>();

        Map<String, Object> summary = new LinkedHashMap<String, Object>();
        summary.put("title", "보험료 계산 결과");
        summary.put("planName", plan.getPlanName());
        summary.put("monthlyPremium", plan.getPremiumSummary().get("monthlyPremium"));
        summary.put("discountedPremium", plan.getPremiumSummary().get("discountedPremium"));
        summary.put("totalJoinAmount", plan.getPremiumSummary().get("totalJoinAmount"));
        summary.put("assistText", plan.getPremiumSummary().get("assistText"));
        summary.put("selectedPackageTab", selectedPackageTab);
        summary.put("selectedCcIndex", selectedCcIndex);
        tabCustomInfo.put("summary", summary);
        tabCustomInfo.put("packages", new ArrayList<Object>());

        Map<String, Object> packageInfo = new LinkedHashMap<String, Object>();
        packageInfo.put("selectedPackageTab", selectedPackageTab);
        packageInfo.put("selectedCcIndex", selectedCcIndex);
        packageInfo.put("packageCards", new ArrayList<Object>());
        tabCustomInfo.put("packageInfo", packageInfo);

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
            treaty.setJoinAmount(normalizedInput.getOrDefault(seed.treatyCd, seed.defaultJoinAmount));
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
            int parentAmount = normalized.getOrDefault(seed.parentTreatyCd, 0);
            if (parentAmount <= 0) {
                normalized.put(seed.treatyCd, 0);
            }
        }

        return normalized;
    }

    private Map<String, Object> buildDefaultInputObj() {
        Map<String, Object> inputObj = new LinkedHashMap<String, Object>();
        for (TreatySeed seed : TREATY_SEEDS) {
            inputObj.put(seed.treatyCd, seed.defaultJoinAmount);
        }
        return inputObj;
    }

    private Map<String, Object> toRequestInputMap(List<TreatyRequestDto> treatyRequestList) {
        Map<String, Object> inputObj = new LinkedHashMap<String, Object>();
        if (treatyRequestList == null) {
            return inputObj;
        }
        for (TreatyRequestDto treatyRequest : treatyRequestList) {
            if (treatyRequest == null || treatyRequest.getId() == null || treatyRequest.getId().trim().isEmpty()) {
                continue;
            }
            inputObj.put(treatyRequest.getId().trim(), normalizeRequestJoinAmount(treatyRequest.getJoinAmount()));
        }
        return inputObj;
    }

    private int normalizeRequestJoinAmount(Long joinAmount) {
        long rawAmount = joinAmount == null ? 0L : Math.max(0L, joinAmount);
        long normalizedUnit = rawAmount >= 10000L ? rawAmount / 10000L : rawAmount;
        return normalizeAmount((int) normalizedUnit);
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

    private String normalizePlanType(String planType) {
        if ("compound".equalsIgnoreCase(planType)) {
            return "compound";
        }
        if ("single".equalsIgnoreCase(planType)) {
            return "single";
        }
        return "template";
    }

    private String normalizeSelectedPackageTab(Object selectedPackageTab) {
        return "sf".equalsIgnoreCase(String.valueOf(selectedPackageTab)) ? "sf" : "cc";
    }

    private Integer normalizeSelectedCcIndex(Object selectedCcIndex) {
        if (!(selectedCcIndex instanceof Number number)) {
            if (selectedCcIndex instanceof String raw) {
                try {
                    return Integer.parseInt(raw.trim());
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
            return null;
        }
        return number.intValue() < 0 ? null : number.intValue();
    }

    private String buildPlanKey(String selectedPackageTab, Integer selectedCcIndex) {
        if ("sf".equals(selectedPackageTab)) {
            return "sf-custom";
        }
        return selectedCcIndex == null ? "cc-template" : "cc-" + selectedCcIndex;
    }

    private String buildPlanName(String selectedPackageTab, Integer selectedCcIndex) {
        if ("sf".equals(selectedPackageTab)) {
            return "셀프 패키지";
        }
        return selectedCcIndex == null ? "추천 패키지" : "추천 패키지 CC " + String.format("%02d", selectedCcIndex + 1);
    }

    private List<PlanDto> singletonPlanList(PlanDto plan) {
        List<PlanDto> planTabList = new ArrayList<PlanDto>();
        if (plan != null) {
            planTabList.add(plan);
        }
        return planTabList;
    }

    private void saveSnapshotPlan(PlanDto plan, long timestamp) {
        try {
            SnapshotRowDto snapshot = new SnapshotRowDto();
            snapshot.setTimestamp(timestamp);
            snapshot.setPayloadJson(objectMapper.writeValueAsString(plan));
            snapshotMapper.insert(snapshot);
        } catch (Exception e) {
            throw new IllegalStateException("CC/SF snapshot 저장에 실패했습니다.", e);
        }
    }

    private Map<String, Object> loadSnapshotInputObj(long timestamp) {
        SnapshotRowDto snapshot = snapshotMapper.findByTimestamp(timestamp);
        if (snapshot == null || snapshot.getPayloadJson() == null || snapshot.getPayloadJson().trim().isEmpty()) {
            throw new IllegalArgumentException("해당 timestamp 상태를 찾을 수 없습니다.");
        }
        try {
            JsonNode root = objectMapper.readTree(snapshot.getPayloadJson());
            JsonNode inputNode = findInputNode(root);
            if (inputNode == null || inputNode.isMissingNode() || !inputNode.isObject()) {
                throw new IllegalArgumentException("snapshot inputObj를 찾을 수 없습니다.");
            }
            return objectMapper.convertValue(inputNode, new TypeReference<Map<String, Object>>() {
            });
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("CC/SF snapshot 복원에 실패했습니다.", e);
        }
    }

    private JsonNode findInputNode(JsonNode root) {
        if (root == null || root.isMissingNode()) {
            return null;
        }
        if (root.has("inputObj")) {
            return root.get("inputObj");
        }
        JsonNode planTabListNode = root.path("planTabList");
        if (planTabListNode.isArray() && planTabListNode.size() > 0 && planTabListNode.get(0).has("inputObj")) {
            return planTabListNode.get(0).get("inputObj");
        }
        JsonNode ccdNode = root.path("ccd");
        if (ccdNode.isArray() && ccdNode.size() > 0 && ccdNode.get(0).has("inputObj")) {
            return ccdNode.get(0).get("inputObj");
        }
        JsonNode sfdNode = root.path("sfd");
        if (sfdNode.isArray() && sfdNode.size() > 0 && sfdNode.get(0).has("inputObj")) {
            return sfdNode.get(0).get("inputObj");
        }
        return null;
    }

    private Map<String, Object> toObjectMap(Map<String, Integer> source) {
        Map<String, Object> inputObj = new LinkedHashMap<String, Object>();
        List<String> keys = new ArrayList<String>(source.keySet());
        Collections.sort(keys);
        for (String key : keys) {
            inputObj.put(key, source.get(key));
        }
        return inputObj;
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
