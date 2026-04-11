package com.bomin.todo.premiumccsf.service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class FcareRules {

    private static final Map<Integer, Set<Integer>> MANDATORY_RULES = new LinkedHashMap<Integer, Set<Integer>>();
    private static final Map<Integer, Set<Integer>> EXCLUSIVE_RULES = new LinkedHashMap<Integer, Set<Integer>>();
    private static final Map<Integer, AmountRule> MIN_JOIN_AMOUNT_RULES = new LinkedHashMap<Integer, AmountRule>();
    private static final Map<Integer, AgeRule> AGE_RULES = new LinkedHashMap<Integer, AgeRule>();

    static {
        MANDATORY_RULES.put(Integer.valueOf(10), setOf(0));
        MANDATORY_RULES.put(Integer.valueOf(11), setOf(2, 3));
        MANDATORY_RULES.put(Integer.valueOf(20), setOf(1));

        EXCLUSIVE_RULES.put(Integer.valueOf(0), setOf(1));
        EXCLUSIVE_RULES.put(Integer.valueOf(2), setOf(3));
        EXCLUSIVE_RULES.put(Integer.valueOf(30), setOf(31, 32));

        MIN_JOIN_AMOUNT_RULES.put(Integer.valueOf(40), new AmountRule(0, 1000L));
        MIN_JOIN_AMOUNT_RULES.put(Integer.valueOf(41), new AmountRule(2, 2000L));
        MIN_JOIN_AMOUNT_RULES.put(Integer.valueOf(42), new AmountRule(10, 500L));

        AGE_RULES.put(Integer.valueOf(0), new AgeRule(20, 60));
        AGE_RULES.put(Integer.valueOf(1), new AgeRule(20, 60));
        AGE_RULES.put(Integer.valueOf(2), new AgeRule(30, 55));
        AGE_RULES.put(Integer.valueOf(3), new AgeRule(30, 55));
        AGE_RULES.put(Integer.valueOf(10), new AgeRule(20, 60));
        AGE_RULES.put(Integer.valueOf(11), new AgeRule(30, 55));
        AGE_RULES.put(Integer.valueOf(20), new AgeRule(25, 65));
        AGE_RULES.put(Integer.valueOf(30), new AgeRule(19, 59));
        AGE_RULES.put(Integer.valueOf(31), new AgeRule(19, 59));
        AGE_RULES.put(Integer.valueOf(32), new AgeRule(19, 59));
        AGE_RULES.put(Integer.valueOf(40), new AgeRule(20, 60));
        AGE_RULES.put(Integer.valueOf(41), new AgeRule(20, 60));
        AGE_RULES.put(Integer.valueOf(42), new AgeRule(20, 60));
    }

    private FcareRules() {
    }

    public static List<Integer> findRemovedTreatyIdList(List<TreatyDesign> inputTreatyDesigns, int insuranceAge) {
        List<TreatyDesign> deduped = dedupeTreaties(inputTreatyDesigns);
        List<TreatyDesign> validTreatyDesignList = validateAndFilter(deduped, insuranceAge);
        Set<Integer> validIdSet = new LinkedHashSet<Integer>();
        List<Integer> removedTreatyIdList = new ArrayList<Integer>();
        int i;

        for (i = 0; i < validTreatyDesignList.size(); i++) {
            validIdSet.add(Integer.valueOf(validTreatyDesignList.get(i).getTreatyId()));
        }

        for (i = 0; i < deduped.size(); i++) {
            Integer treatyId = Integer.valueOf(deduped.get(i).getTreatyId());
            if (!validIdSet.contains(treatyId)) {
                removedTreatyIdList.add(treatyId);
            }
        }

        return removedTreatyIdList;
    }

    public static List<TreatyDesign> validateAndFilter(List<TreatyDesign> inputTreatyDesigns, int insuranceAge) {
        return validateAndCollect(inputTreatyDesigns, insuranceAge).getValidTreatyDesignList();
    }

    public static Map<Integer, List<String>> findRemovedTreatyReasonMap(List<TreatyDesign> inputTreatyDesigns, int insuranceAge) {
        return validateAndCollect(inputTreatyDesigns, insuranceAge).getRemovedReasonMap();
    }

    private static ValidationResult validateAndCollect(List<TreatyDesign> inputTreatyDesigns, int insuranceAge) {
        List<TreatyDesign> workingList = new ArrayList<TreatyDesign>(dedupeTreaties(inputTreatyDesigns));
        Map<Integer, LinkedHashSet<String>> removedReasonSetMap = new LinkedHashMap<Integer, LinkedHashSet<String>>();
        boolean changed = true;

        while (changed) {
            changed = false;

            Set<Integer> removedThisRound = new LinkedHashSet<Integer>();
            Map<Integer, TreatyDesign> aliveMap = toAliveMap(workingList);
            int i;

            // 1. 없는 특약 제거
            for (i = 0; i < workingList.size(); i++) {
                TreatyDesign design = workingList.get(i);
                if (TreatyEnum.getById(design.getTreatyId()) == null) {
                    markRemoved(removedThisRound, removedReasonSetMap, design.getTreatyId(), "UNKNOWN_TREATY");
                }
            }

            // 2. 가입나이 범위 벗어난 특약 제거
            for (i = 0; i < workingList.size(); i++) {
                TreatyDesign design = workingList.get(i);
                int treatyId = design.getTreatyId();
                AgeRule ageRule;

                if (removedThisRound.contains(Integer.valueOf(treatyId))) {
                    continue;
                }

                ageRule = AGE_RULES.get(Integer.valueOf(treatyId));
                if (ageRule == null) {
                    continue;
                }

                if (insuranceAge < ageRule.getMinAge() || insuranceAge > ageRule.getMaxAge()) {
                    markRemoved(
                            removedThisRound,
                            removedReasonSetMap,
                            treatyId,
                            "AGE_OUT_OF_RANGE(" + ageRule.getMinAge() + "~" + ageRule.getMaxAge() + ")"
                    );
                }
            }

            // 3. 필수 특약 누락 제거
            for (i = 0; i < workingList.size(); i++) {
                TreatyDesign design = workingList.get(i);
                int treatyId = design.getTreatyId();
                Set<Integer> mandatoryIds;
                List<Integer> missingMandatoryIds;
                Iterator<Integer> mandatoryIterator;

                if (removedThisRound.contains(Integer.valueOf(treatyId))) {
                    continue;
                }

                mandatoryIds = MANDATORY_RULES.get(Integer.valueOf(treatyId));
                if (mandatoryIds == null) {
                    continue;
                }

                missingMandatoryIds = new ArrayList<Integer>();
                mandatoryIterator = mandatoryIds.iterator();
                while (mandatoryIterator.hasNext()) {
                    Integer requiredId = mandatoryIterator.next();
                    if (!aliveMap.containsKey(requiredId) || removedThisRound.contains(requiredId)) {
                        missingMandatoryIds.add(requiredId);
                    }
                }

                if (!missingMandatoryIds.isEmpty()) {
                    markRemoved(removedThisRound, removedReasonSetMap, treatyId, "MANDATORY_MISSING" + missingMandatoryIds);
                }
            }

            // 4. 동시가입 불가 제거
            for (i = 0; i < workingList.size(); i++) {
                TreatyDesign design = workingList.get(i);
                Integer keyId = Integer.valueOf(design.getTreatyId());
                Set<Integer> exclusiveTargets;
                Iterator<Integer> targetIterator;

                if (removedThisRound.contains(keyId)) {
                    continue;
                }

                exclusiveTargets = EXCLUSIVE_RULES.get(keyId);
                if (exclusiveTargets == null) {
                    continue;
                }

                targetIterator = exclusiveTargets.iterator();
                while (targetIterator.hasNext()) {
                    Integer targetId = targetIterator.next();
                    if (aliveMap.containsKey(targetId) && !removedThisRound.contains(targetId)) {
                        markRemoved(removedThisRound, removedReasonSetMap, targetId.intValue(), "EXCLUSIVE_BY(" + keyId + ")");
                    }
                }
            }

            // 5. 가입금액 의존 제거
            for (i = 0; i < workingList.size(); i++) {
                TreatyDesign design = workingList.get(i);
                int treatyId = design.getTreatyId();
                AmountRule amountRule;
                TreatyDesign requiredDesign;

                if (removedThisRound.contains(Integer.valueOf(treatyId))) {
                    continue;
                }

                amountRule = MIN_JOIN_AMOUNT_RULES.get(Integer.valueOf(treatyId));
                if (amountRule == null) {
                    continue;
                }

                requiredDesign = aliveMap.get(Integer.valueOf(amountRule.getRequiredTreatyId()));
                if (requiredDesign == null || removedThisRound.contains(Integer.valueOf(amountRule.getRequiredTreatyId()))) {
                    markRemoved(
                            removedThisRound,
                            removedReasonSetMap,
                            treatyId,
                            "AMOUNT_REQUIRED_TREATY_MISSING(" + amountRule.getRequiredTreatyId() + ")"
                    );
                    continue;
                }

                if (requiredDesign.getJoinAmount() < amountRule.getMinJoinAmount()) {
                    markRemoved(
                            removedThisRound,
                            removedReasonSetMap,
                            treatyId,
                            "AMOUNT_TOO_LOW(" + amountRule.getRequiredTreatyId() + "<" + amountRule.getMinJoinAmount() + ")"
                    );
                }
            }

            // 6. 이번 라운드에서 제거된 특약의 그룹 전체 제거
            Set<String> removedGroupNames = new LinkedHashSet<String>();
            Iterator<Integer> removedIterator = removedThisRound.iterator();

            while (removedIterator.hasNext()) {
                TreatyEnum treatyEnum = TreatyEnum.getById(removedIterator.next().intValue());
                if (treatyEnum != null) {
                    removedGroupNames.add(treatyEnum.getPlanSimpleName());
                }
            }

            if (!removedGroupNames.isEmpty()) {
                for (i = 0; i < workingList.size(); i++) {
                    TreatyDesign design = workingList.get(i);
                    Integer treatyId = Integer.valueOf(design.getTreatyId());
                    TreatyEnum treatyEnum;
                    String groupName;

                    if (removedThisRound.contains(treatyId)) {
                        continue;
                    }

                    treatyEnum = TreatyEnum.getById(design.getTreatyId());
                    if (treatyEnum == null) {
                        continue;
                    }

                    groupName = treatyEnum.getPlanSimpleName();
                    if (removedGroupNames.contains(groupName)) {
                        markRemoved(removedThisRound, removedReasonSetMap, treatyId.intValue(), "GROUP_CHAIN(" + groupName + ")");
                    }
                }
            }

            // 7. 실제 제거
            if (!removedThisRound.isEmpty()) {
                Iterator<TreatyDesign> iterator = workingList.iterator();
                while (iterator.hasNext()) {
                    TreatyDesign design = iterator.next();
                    if (removedThisRound.contains(Integer.valueOf(design.getTreatyId()))) {
                        iterator.remove();
                    }
                }
                changed = true;
            }
        }

        return new ValidationResult(copyTreatyList(workingList), toReasonMap(removedReasonSetMap));
    }

    private static void markRemoved(Set<Integer> removedThisRound,
                                    Map<Integer, LinkedHashSet<String>> removedReasonSetMap,
                                    int treatyId,
                                    String reason) {
        Integer key = Integer.valueOf(treatyId);
        LinkedHashSet<String> reasonSet = removedReasonSetMap.get(key);

        removedThisRound.add(key);
        if (reasonSet == null) {
            reasonSet = new LinkedHashSet<String>();
            removedReasonSetMap.put(key, reasonSet);
        }
        reasonSet.add(reason);
    }

    private static List<TreatyDesign> dedupeTreaties(List<TreatyDesign> inputTreatyDesigns) {
        Map<Integer, TreatyDesign> dedupedMap = new LinkedHashMap<Integer, TreatyDesign>();
        List<TreatyDesign> result = new ArrayList<TreatyDesign>();
        int i;

        if (inputTreatyDesigns == null || inputTreatyDesigns.isEmpty()) {
            return result;
        }

        for (i = 0; i < inputTreatyDesigns.size(); i++) {
            TreatyDesign design = inputTreatyDesigns.get(i);
            Integer treatyId = Integer.valueOf(design.getTreatyId());
            if (!dedupedMap.containsKey(treatyId)) {
                dedupedMap.put(treatyId, design);
            }
        }

        result.addAll(dedupedMap.values());
        return result;
    }

    private static Map<Integer, TreatyDesign> toAliveMap(List<TreatyDesign> workingList) {
        Map<Integer, TreatyDesign> aliveMap = new LinkedHashMap<Integer, TreatyDesign>();
        int i;

        for (i = 0; i < workingList.size(); i++) {
            TreatyDesign design = workingList.get(i);
            Integer treatyId = Integer.valueOf(design.getTreatyId());
            if (!aliveMap.containsKey(treatyId)) {
                aliveMap.put(treatyId, design);
            }
        }

        return aliveMap;
    }

    private static Map<Integer, List<String>> toReasonMap(Map<Integer, LinkedHashSet<String>> removedReasonSetMap) {
        Map<Integer, List<String>> removedReasonMap = new LinkedHashMap<Integer, List<String>>();
        Iterator<Map.Entry<Integer, LinkedHashSet<String>>> iterator = removedReasonSetMap.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<Integer, LinkedHashSet<String>> entry = iterator.next();
            removedReasonMap.put(entry.getKey(), new ArrayList<String>(entry.getValue()));
        }

        return removedReasonMap;
    }

    private static List<TreatyDesign> copyTreatyList(List<TreatyDesign> source) {
        return new ArrayList<TreatyDesign>(source);
    }

    private static Set<Integer> setOf(int value1) {
        Set<Integer> set = new LinkedHashSet<Integer>();
        set.add(Integer.valueOf(value1));
        return set;
    }

    private static Set<Integer> setOf(int value1, int value2) {
        Set<Integer> set = new LinkedHashSet<Integer>();
        set.add(Integer.valueOf(value1));
        set.add(Integer.valueOf(value2));
        return set;
    }

    private static Set<Integer> setOf(int value1, int value2, int value3) {
        Set<Integer> set = new LinkedHashSet<Integer>();
        set.add(Integer.valueOf(value1));
        set.add(Integer.valueOf(value2));
        set.add(Integer.valueOf(value3));
        return set;
    }

    public static void main(String[] args) {
        List<TreatyDesign> inputTreatyDesigns = new ArrayList<TreatyDesign>();
        int insuranceAge = 58;

        inputTreatyDesigns.add(new TreatyDesign(0, 1500L));
        inputTreatyDesigns.add(new TreatyDesign(1, 1000L));
        inputTreatyDesigns.add(new TreatyDesign(2, 1000L));
        inputTreatyDesigns.add(new TreatyDesign(3, 1000L));
        inputTreatyDesigns.add(new TreatyDesign(10, 500L));
        inputTreatyDesigns.add(new TreatyDesign(11, 500L));
        inputTreatyDesigns.add(new TreatyDesign(40, 100L));
        inputTreatyDesigns.add(new TreatyDesign(41, 100L));
        inputTreatyDesigns.add(new TreatyDesign(999, 100L));

        System.out.println("removedTreatyIdList = " + findRemovedTreatyIdList(inputTreatyDesigns, insuranceAge));
        System.out.println("removedReasonMap = " + findRemovedTreatyReasonMap(inputTreatyDesigns, insuranceAge));
        System.out.println("validTreatyDesignList = " + validateAndFilter(inputTreatyDesigns, insuranceAge));
    }

    public static final class TreatyDesign {
        private final int treatyId;
        private final long joinAmount;

        public TreatyDesign(int treatyId, long joinAmount) {
            this.treatyId = treatyId;
            this.joinAmount = joinAmount;
        }

        public int getTreatyId() {
            return treatyId;
        }

        public long getJoinAmount() {
            return joinAmount;
        }

        public String toString() {
            return "TreatyDesign{treatyId=" + treatyId + ", joinAmount=" + joinAmount + "}";
        }
    }

    public static final class AmountRule {
        private final int requiredTreatyId;
        private final long minJoinAmount;

        public AmountRule(int requiredTreatyId, long minJoinAmount) {
            this.requiredTreatyId = requiredTreatyId;
            this.minJoinAmount = minJoinAmount;
        }

        public int getRequiredTreatyId() {
            return requiredTreatyId;
        }

        public long getMinJoinAmount() {
            return minJoinAmount;
        }
    }

    public static final class AgeRule {
        private final int minAge;
        private final int maxAge;

        public AgeRule(int minAge, int maxAge) {
            this.minAge = minAge;
            this.maxAge = maxAge;
        }

        public int getMinAge() {
            return minAge;
        }

        public int getMaxAge() {
            return maxAge;
        }
    }

    private static final class ValidationResult {
        private final List<TreatyDesign> validTreatyDesignList;
        private final Map<Integer, List<String>> removedReasonMap;

        private ValidationResult(List<TreatyDesign> validTreatyDesignList, Map<Integer, List<String>> removedReasonMap) {
            this.validTreatyDesignList = validTreatyDesignList;
            this.removedReasonMap = removedReasonMap;
        }

        public List<TreatyDesign> getValidTreatyDesignList() {
            return validTreatyDesignList;
        }

        public Map<Integer, List<String>> getRemovedReasonMap() {
            return removedReasonMap;
        }
    }
}
