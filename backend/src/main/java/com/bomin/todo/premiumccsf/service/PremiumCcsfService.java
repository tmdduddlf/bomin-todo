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
    // 화면과 계산 로직이 공통으로 사용하는 허용 가입금액 목록이다.
    private static final List<Integer> AMOUNT_OPTIONS = Arrays.asList(0, 500, 1000, 1500, 2000);

    // 특약의 기본 메타데이터다.
    // 화면/계산 모두 여기서 시작하므로 코드, 이름, 그룹, 기본금액, 부모특약을 한 곳에 모아둔다.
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

    // CC/SF 화면은 이 단일 calculate 엔드포인트만 호출한다.
    // planType에 따라 template, compound, single 계산을 분기하지만
    // 최종적으로는 항상 planTabList 1건을 응답하는 같은 형태를 유지한다.
    public CalculateResponseDto calculate(CalculateRequestDto request) {
        CalculateRequestDto safeRequest = request == null ? new CalculateRequestDto() : request;
        String calculationPlanType = normalizePlanType(safeRequest.getPlanType());

        // planType에 따라 실제 계산 입력을 만든다.
        // template는 서버 기본값, compound는 timestamp 복원, single은 화면에서 보낸 treatyRequestList를 사용한다.
        Map<String, Object> requestInput = switch (calculationPlanType) {
            case "compound" -> resolveCompoundInput(safeRequest);
            case "single" -> toRequestInputMap(safeRequest.getTreatyRequestList());
            default -> buildDefaultInputObj();
        };

        // selectedPackageTab, selectedCcIndex는 화면이 어떤 가설을 보고 있는지 나타내는 표식이다.
        // 요청에 명시된 값이 없으면 snapshot inputObj에 있던 값을 계속 사용한다.
        String selectedPackageTab = normalizeSelectedPackageTab(
                safeRequest.getSelectedPackageTab() == null ? requestInput.get("selectedPackageTab") : safeRequest.getSelectedPackageTab()
        );
        Integer selectedCcIndex = safeRequest.getSelectedCcIndex() != null
                ? normalizeSelectedCcIndex(safeRequest.getSelectedCcIndex())
                : normalizeSelectedCcIndex(requestInput.get("selectedCcIndex"));

        Map<String, Object> taggedInput = new LinkedHashMap<String, Object>(requestInput);
        taggedInput.put("selectedPackageTab", selectedPackageTab);
        taggedInput.put("selectedCcIndex", selectedCcIndex);

        // 화면에서 바로 렌더링할 수 있는 1건짜리 plan을 만든다.
        PlanDto plan = buildPlan(
                calculationPlanType,
                buildPlanKey(selectedPackageTab, selectedCcIndex),
                buildPlanName(selectedPackageTab, selectedCcIndex),
                taggedInput
        );

        CalculateResponseDto response = new CalculateResponseDto();
        response.setAmountOptions(new ArrayList<Integer>(AMOUNT_OPTIONS));
        response.setPlanTabList(singletonPlanList(plan));

        // single 재계산은 공유/복원을 위해 snapshot을 저장한다.
        if ("single".equals(calculationPlanType)) {
            long savedTimestamp = System.currentTimeMillis();
            saveSnapshotPlan(plan, savedTimestamp);
            response.setSavedTimestamp(savedTimestamp);
        }

        return response;
    }

    // compound는 timestamp snapshot을 우선 복원하고,
    // timestamp가 없으면 treatyRequestList 또는 기본 입력으로 보정한다.
    private Map<String, Object> resolveCompoundInput(CalculateRequestDto request) {
        Long timestamp = request == null ? null : request.getTimestamp();
        if (timestamp != null && timestamp > 0) {
            return loadSnapshotInputObj(timestamp);
        }
        Map<String, Object> requestInput = toRequestInputMap(request == null ? null : request.getTreatyRequestList());
        return requestInput.isEmpty() ? buildDefaultInputObj() : requestInput;
    }

    // 실제 보험료 계산 결과 1건을 만드는 함수다.
    // 입력 정규화 -> treatyList 생성 -> 요약값 계산 -> tabCustomInfo 생성 순서로 구성한다.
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

    // inputObj에는 화면이 다시 읽어야 할 값만 담는다.
    // 특약 금액과 현재 탭/추천 인덱스가 모두 여기에 기록된다.
    private Map<String, Object> buildInputObj(Map<String, Integer> normalizedInput, String selectedPackageTab, Integer selectedCcIndex) {
        Map<String, Object> inputObj = toObjectMap(normalizedInput);
        inputObj.put("selectedPackageTab", selectedPackageTab);
        inputObj.put("selectedCcIndex", selectedCcIndex);
        return inputObj;
    }

    // tabCustomInfo는 화면 전용 가공 데이터다.
    // 보험료 요약, 패키지 정보, 그룹별 섹션과 드롭다운 정보를 한 번에 묶어서 내려준다.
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

    // 모든 특약 드롭다운에서 공통으로 사용하는 선택지 목록이다.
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

    // 정규화된 입력값을 기반으로 treatyList를 만든다.
    // 각 특약에는 코드, 이름, 그룹, 부모특약, 기본금액, 현재 가입금액이 함께 들어간다.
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

    // raw input을 허용 가입금액 규칙에 맞게 보정한다.
    // 또한 부모특약이 0이면 자식특약은 무조건 0으로 떨어뜨린다.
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

    // template 계산 시 사용할 기본 입력값이다.
    private Map<String, Object> buildDefaultInputObj() {
        Map<String, Object> inputObj = new LinkedHashMap<String, Object>();
        for (TreatySeed seed : TREATY_SEEDS) {
            inputObj.put(seed.treatyCd, seed.defaultJoinAmount);
        }
        return inputObj;
    }

    // 화면에서 보낸 treatyRequestList를 내부 inputObj 형태로 바꾼다.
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

    // 화면 입력은 원 단위 예시를 사용하므로,
    // 내부 계산 전에 만원 단위로 내려서 허용 가입금액 옵션에 맞춘다.
    private int normalizeRequestJoinAmount(Long joinAmount) {
        long rawAmount = joinAmount == null ? 0L : Math.max(0L, joinAmount);
        long normalizedUnit = rawAmount >= 10000L ? rawAmount / 10000L : rawAmount;
        return normalizeAmount((int) normalizedUnit);
    }

    // 허용 옵션 이하의 가장 가까운 값을 선택한다.
    private int normalizeAmount(int requestedAmount) {
        int normalized = AMOUNT_OPTIONS.get(0);
        for (Integer option : AMOUNT_OPTIONS) {
            if (option <= requestedAmount) {
                normalized = option;
            }
        }
        return normalized;
    }

    // 다양한 타입으로 들어올 수 있는 값을 int로 안전하게 바꾼다.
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

    // planType은 template / compound / single 세 값만 허용한다.
    private String normalizePlanType(String planType) {
        if ("compound".equalsIgnoreCase(planType)) {
            return "compound";
        }
        if ("single".equalsIgnoreCase(planType)) {
            return "single";
        }
        return "template";
    }

    // selectedPackageTab은 cc / sf만 허용한다.
    private String normalizeSelectedPackageTab(Object selectedPackageTab) {
        return "sf".equalsIgnoreCase(String.valueOf(selectedPackageTab)) ? "sf" : "cc";
    }

    // selectedCcIndex는 숫자만 허용하고 음수는 null로 보정한다.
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

    // 탭/인덱스 상태에 맞는 planKey를 만든다.
    private String buildPlanKey(String selectedPackageTab, Integer selectedCcIndex) {
        if ("sf".equals(selectedPackageTab)) {
            return "sf-custom";
        }
        return selectedCcIndex == null ? "cc-template" : "cc-" + selectedCcIndex;
    }

    // 탭/인덱스 상태에 맞는 화면용 planName을 만든다.
    private String buildPlanName(String selectedPackageTab, Integer selectedCcIndex) {
        if ("sf".equals(selectedPackageTab)) {
            return "셀프 패키지";
        }
        return selectedCcIndex == null ? "추천 패키지" : "추천 패키지 CC " + String.format("%02d", selectedCcIndex + 1);
    }

    // 현재 설계는 항상 1건만 내려주기 때문에 singleton list로 감싼다.
    private List<PlanDto> singletonPlanList(PlanDto plan) {
        List<PlanDto> planTabList = new ArrayList<PlanDto>();
        if (plan != null) {
            planTabList.add(plan);
        }
        return planTabList;
    }

    // single 계산 결과를 snapshot 테이블에 저장한다.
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

    // compound 복원 시에는 snapshot payload에서 inputObj만 꺼내와 다시 계산한다.
    // 즉 저장된 결과를 그대로 내려주지 않고, 저장된 입력으로 다시 계산한다.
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

    // snapshot payload 구조가 바뀌어도 inputObj만 찾으면 복원 가능하도록
    // 여러 위치를 순서대로 허용한다.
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

    // int map을 화면/JSON용 object map으로 바꿀 때는 key 순서를 고정한다.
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
