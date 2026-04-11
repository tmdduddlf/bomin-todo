package com.bomin.todo.premiumccsf.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public final class FcareRules {

    private FcareRules() {
    }

    private static final Map<Integer, Set<Integer>> MANDATORY_RULES = Map.ofEntries(
            Map.entry(10, Set.of(0)),
            Map.entry(11, Set.of(2, 3)),
            Map.entry(20, Set.of(1))
    );

    private static final Map<Integer, Set<Integer>> EXCLUSIVE_RULES = Map.ofEntries(
            Map.entry(0, Set.of(1)),
            Map.entry(2, Set.of(3)),
            Map.entry(30, Set.of(31, 32))
    );

    private static final Map<Integer, AmountRule> MIN_JOIN_AMOUNT_RULES = Map.ofEntries(
            Map.entry(40, new AmountRule(0, 1000L)),
            Map.entry(41, new AmountRule(2, 2000L)),
            Map.entry(42, new AmountRule(10, 500L))
    );

    private static final Map<Integer, AgeRule> AGE_RULES = Map.ofEntries(
            Map.entry(0, new AgeRule(20, 60)),
            Map.entry(1, new AgeRule(20, 60)),
            Map.entry(2, new AgeRule(30, 55)),
            Map.entry(3, new AgeRule(30, 55)),
            Map.entry(10, new AgeRule(20, 60)),
            Map.entry(11, new AgeRule(30, 55)),
            Map.entry(20, new AgeRule(25, 65)),
            Map.entry(30, new AgeRule(19, 59)),
            Map.entry(31, new AgeRule(19, 59)),
            Map.entry(32, new AgeRule(19, 59)),
            Map.entry(40, new AgeRule(20, 60)),
            Map.entry(41, new AgeRule(20, 60)),
            Map.entry(42, new AgeRule(20, 60))
    );

    public static List<Integer> findRemovedTreatyIdList(List<TreatyDesign> inputTreatyDesigns, int insuranceAge) {
        List<TreatyDesign> deduped = dedupeTreaties(inputTreatyDesigns);
        Set<Integer> validIdSet = validateAndFilter(deduped, insuranceAge).stream()
                .map(TreatyDesign::treatyId)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        return deduped.stream()
                .map(TreatyDesign::treatyId)
                .filter(id -> !validIdSet.contains(id))
                .toList();
    }

    public static List<TreatyDesign> validateAndFilter(List<TreatyDesign> inputTreatyDesigns, int insuranceAge) {
        return validateAndCollect(inputTreatyDesigns, insuranceAge).validTreatyDesignList();
    }

    public static Map<Integer, List<String>> findRemovedTreatyReasonMap(List<TreatyDesign> inputTreatyDesigns, int insuranceAge) {
        return validateAndCollect(inputTreatyDesigns, insuranceAge).removedReasonMap();
    }

    private static ValidationResult validateAndCollect(List<TreatyDesign> inputTreatyDesigns, int insuranceAge) {
        List<TreatyDesign> workingList = new ArrayList<>(dedupeTreaties(inputTreatyDesigns));
        Map<Integer, LinkedHashSet<String>> removedReasonSetMap = new LinkedHashMap<>();
        boolean changed = true;

        while (changed) {
            changed = false;
            Set<Integer> removedThisRound = new LinkedHashSet<>();
            Map<Integer, TreatyDesign> aliveMap = toAliveMap(workingList);

            // 1. TreatyEnum 에 없는 특약 제거
            for (TreatyDesign design : workingList) {
                if (TreatyEnum.getById(design.treatyId()) == null) {
                    markRemoved(removedThisRound, removedReasonSetMap, design.treatyId(), "UNKNOWN_TREATY");
                }
            }

            // 2. 가입나이 범위 벗어난 특약 제거
            for (TreatyDesign design : workingList) {
                int treatyId = design.treatyId();
                if (removedThisRound.contains(treatyId)) {
                    continue;
                }
                AgeRule ageRule = AGE_RULES.get(treatyId);
                if (ageRule == null) {
                    continue;
                }
                if (insuranceAge < ageRule.minAge() || insuranceAge > ageRule.maxAge()) {
                    markRemoved(removedThisRound, removedReasonSetMap, treatyId,
                            "AGE_OUT_OF_RANGE(" + ageRule.minAge() + "~" + ageRule.maxAge() + ")");
                }
            }

            // 3. 필수 특약 누락 특약 제거
            for (TreatyDesign design : workingList) {
                int treatyId = design.treatyId();
                if (removedThisRound.contains(treatyId)) {
                    continue;
                }
                Set<Integer> mandatoryIds = MANDATORY_RULES.get(treatyId);
                if (mandatoryIds == null) {
                    continue;
                }
                List<Integer> missingMandatoryIds = mandatoryIds.stream()
                        .filter(requiredId -> !aliveMap.containsKey(requiredId) || removedThisRound.contains(requiredId))
                        .toList();
                if (!missingMandatoryIds.isEmpty()) {
                    markRemoved(removedThisRound, removedReasonSetMap, treatyId, "MANDATORY_MISSING" + missingMandatoryIds);
                }
            }

            // 4. 동시가입 불가 특약 제거 (key 생존 우선)
            for (TreatyDesign design : workingList) {
                int keyId = design.treatyId();
                if (removedThisRound.contains(keyId)) {
                    continue;
                }
                Set<Integer> exclusiveTargets = EXCLUSIVE_RULES.get(keyId);
                if (exclusiveTargets == null) {
                    continue;
                }
                for (Integer targetId : exclusiveTargets) {
                    if (aliveMap.containsKey(targetId) && !removedThisRound.contains(targetId)) {
                        markRemoved(removedThisRound, removedReasonSetMap, targetId, "EXCLUSIVE_BY(" + keyId + ")");
                    }
                }
            }

            // 5. 가입금액 의존 조건 불충족 특약 제거
            for (TreatyDesign design : workingList) {
                int treatyId = design.treatyId();
                if (removedThisRound.contains(treatyId)) {
                    continue;
                }
                AmountRule amountRule = MIN_JOIN_AMOUNT_RULES.get(treatyId);
                if (amountRule == null) {
                    continue;
                }
                TreatyDesign requiredDesign = aliveMap.get(amountRule.requiredTreatyId());
                if (requiredDesign == null || removedThisRound.contains(amountRule.requiredTreatyId())) {
                    markRemoved(removedThisRound, removedReasonSetMap, treatyId,
                            "AMOUNT_REQUIRED_TREATY_MISSING(" + amountRule.requiredTreatyId() + ")");
                    continue;
                }
                if (requiredDesign.joinAmount() < amountRule.minJoinAmount()) {
                    markRemoved(removedThisRound, removedReasonSetMap, treatyId,
                            "AMOUNT_TOO_LOW(" + amountRule.requiredTreatyId() + "<" + amountRule.minJoinAmount() + ")");
                }
            }

            // 6. 이번 루프에서 제거된 특약과 같은 그룹 전체 제거
            Set<String> removedGroupNames = removedThisRound.stream()
                    .map(TreatyEnum::getById)
                    .filter(Objects::nonNull)
                    .map(TreatyEnum::getPlanSimpleName)
                    .collect(Collectors.toCollection(LinkedHashSet::new));

            if (!removedGroupNames.isEmpty()) {
                for (TreatyDesign design : workingList) {
                    int treatyId = design.treatyId();
                    if (removedThisRound.contains(treatyId)) {
                        continue;
                    }
                    TreatyEnum treatyEnum = TreatyEnum.getById(treatyId);
                    if (treatyEnum == null) {
                        continue;
                    }
                    String groupName = treatyEnum.getPlanSimpleName();
                    if (removedGroupNames.contains(groupName)) {
                        markRemoved(removedThisRound, removedReasonSetMap, treatyId, "GROUP_CHAIN(" + groupName + ")");
                    }
                }
            }

            // 7. 실제 제거 적용 + 안정화 반복
            if (!removedThisRound.isEmpty()) {
                workingList.removeIf(design -> removedThisRound.contains(design.treatyId()));
                changed = true;
            }
        }

        Map<Integer, List<String>> removedReasonMap = new LinkedHashMap<>();
        for (Map.Entry<Integer, LinkedHashSet<String>> entry : removedReasonSetMap.entrySet()) {
            removedReasonMap.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        return new ValidationResult(List.copyOf(workingList), removedReasonMap);
    }

    private static void markRemoved(Set<Integer> removedThisRound,
                                    Map<Integer, LinkedHashSet<String>> removedReasonSetMap,
                                    int treatyId,
                                    String reason) {
        removedThisRound.add(treatyId);
        removedReasonSetMap.computeIfAbsent(treatyId, k -> new LinkedHashSet<>()).add(reason);
    }

    private static List<TreatyDesign> dedupeTreaties(List<TreatyDesign> inputTreatyDesigns) {
        if (inputTreatyDesigns == null || inputTreatyDesigns.isEmpty()) {
            return List.of();
        }
        Map<Integer, TreatyDesign> dedupedMap = new LinkedHashMap<>();
        for (TreatyDesign design : inputTreatyDesigns) {
            dedupedMap.putIfAbsent(design.treatyId(), design);
        }
        return new ArrayList<>(dedupedMap.values());
    }

    private static Map<Integer, TreatyDesign> toAliveMap(List<TreatyDesign> workingList) {
        Map<Integer, TreatyDesign> aliveMap = new LinkedHashMap<>();
        for (TreatyDesign design : workingList) {
            aliveMap.putIfAbsent(design.treatyId(), design);
        }
        return aliveMap;
    }

    public static void main(String[] args) {
        List<TreatyDesign> inputTreatyDesigns = List.of(
                new TreatyDesign(0, 1500),
                new TreatyDesign(1, 1000),
                new TreatyDesign(2, 1000),
                new TreatyDesign(3, 1000),
                new TreatyDesign(10, 500),
                new TreatyDesign(11, 500),
                new TreatyDesign(40, 100),
                new TreatyDesign(41, 100),
                new TreatyDesign(999, 100)
        );

        int insuranceAge = 58;
        List<Integer> removedTreatyIdList = findRemovedTreatyIdList(inputTreatyDesigns, insuranceAge);
        Map<Integer, List<String>> removedReasonMap = findRemovedTreatyReasonMap(inputTreatyDesigns, insuranceAge);
        List<TreatyDesign> validTreatyDesignList = validateAndFilter(inputTreatyDesigns, insuranceAge);

        System.out.println("removedTreatyIdList = " + removedTreatyIdList);
        System.out.println("removedReasonMap = " + removedReasonMap);
        System.out.println("validTreatyDesignList = " + validTreatyDesignList);
    }

    public record TreatyDesign(int treatyId, long joinAmount) {
    }

    public record AmountRule(int requiredTreatyId, long minJoinAmount) {
    }

    public record AgeRule(int minAge, int maxAge) {
    }

    private record ValidationResult(List<TreatyDesign> validTreatyDesignList,
                                    Map<Integer, List<String>> removedReasonMap) {
    }
}
