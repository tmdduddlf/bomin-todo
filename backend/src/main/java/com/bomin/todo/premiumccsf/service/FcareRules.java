package com.bomin.todo.premiumccsf.service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class FcareRules {

    // "A 특약은 B 특약이 반드시 있어야 한다" 라는 의존 규칙을 들고 있는 맵이다.
    // key   : 검사 대상 특약 id
    // value : 같이 살아 있어야 하는 필수 특약 id 목록
    private static final Map<Integer, Set<Integer>> MANDATORY_RULES = new LinkedHashMap<Integer, Set<Integer>>();

    // "A 특약이 살아 있으면 B 특약은 제거한다" 라는 배타 규칙을 들고 있는 맵이다.
    // key   : 우선권이 있는 특약 id
    // value : key 때문에 제거될 특약 id 목록
    private static final Map<Integer, Set<Integer>> EXCLUSIVE_RULES = new LinkedHashMap<Integer, Set<Integer>>();

    // "A 특약은 B 특약의 가입금액이 최소 얼마 이상이어야 한다" 라는 금액 의존 규칙 맵이다.
    // key   : 검사 대상 특약 id
    // value : 기준 특약 id + 최소 가입금액
    private static final Map<Integer, AmountRule> MIN_JOIN_AMOUNT_RULES = new LinkedHashMap<Integer, AmountRule>();

    // 특약별 가입 가능 나이 범위를 들고 있는 맵이다.
    // 룰이 없는 특약은 나이로 제거하지 않는다.
    private static final Map<Integer, AgeRule> AGE_RULES = new LinkedHashMap<Integer, AgeRule>();

    static {
        // 10번은 0번이 있어야 한다.
        MANDATORY_RULES.put(Integer.valueOf(10), setOf(0));
        // 11번은 2번과 3번이 둘 다 있어야 한다.
        MANDATORY_RULES.put(Integer.valueOf(11), setOf(2, 3));
        // 20번은 1번이 있어야 한다.
        MANDATORY_RULES.put(Integer.valueOf(20), setOf(1));

        // 0번이 살아 있으면 1번은 같이 가져갈 수 없다.
        EXCLUSIVE_RULES.put(Integer.valueOf(0), setOf(1));
        // 2번이 살아 있으면 3번은 제거 대상이다.
        EXCLUSIVE_RULES.put(Integer.valueOf(2), setOf(3));
        // 30번이 살아 있으면 31, 32는 제거 대상이다.
        EXCLUSIVE_RULES.put(Integer.valueOf(30), setOf(31, 32));

        // 40번은 0번 가입금액이 1000 이상이어야 한다.
        MIN_JOIN_AMOUNT_RULES.put(Integer.valueOf(40), new AmountRule(0, "1000"));
        // 41번은 2번 가입금액이 2000 이상이어야 한다.
        MIN_JOIN_AMOUNT_RULES.put(Integer.valueOf(41), new AmountRule(2, "2000"));
        // 42번은 10번 가입금액이 500 이상이어야 한다.
        MIN_JOIN_AMOUNT_RULES.put(Integer.valueOf(42), new AmountRule(10, "500"));

        // 아래는 특약별 허용 보험나이 구간이다.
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

    // 최종적으로 제거된 특약 id 목록만 간단히 받고 싶을 때 사용하는 진입 메서드다.
    // 내부적으로는 "유효 특약 리스트"를 먼저 계산한 뒤,
    // 원본과 비교해서 빠진 id를 제거 목록으로 만든다.
    public static List<Integer> findRemovedTreatyIdList(List<TreatyDesign> inputTreatyDesigns, int insuranceAge) {
        // 같은 특약 id가 여러 번 들어오면 첫 번째 것만 남긴다.
        List<TreatyDesign> deduped = dedupeTreaties(inputTreatyDesigns);

        // 실제 룰을 돌려 살아남은 특약 리스트를 구한다.
        List<TreatyDesign> validTreatyDesignList = validateAndFilter(deduped, insuranceAge);

        // 살아남은 특약 id를 Set으로 들고 있으면 contains 검사 비용이 낮고 읽기도 쉽다.
        Set<Integer> validIdSet = new LinkedHashSet<Integer>();

        // 최종 반환할 "제거된 특약 id" 리스트다.
        List<Integer> removedTreatyIdList = new ArrayList<Integer>();
        int i;

        // 살아남은 특약 id를 Set에 모은다.
        for (i = 0; i < validTreatyDesignList.size(); i++) {
            validIdSet.add(Integer.valueOf(validTreatyDesignList.get(i).getTreatyId()));
        }

        // dedupe된 원본을 기준으로 보면서, validIdSet에 없으면 제거된 것으로 본다.
        for (i = 0; i < deduped.size(); i++) {
            Integer treatyId = Integer.valueOf(deduped.get(i).getTreatyId());
            if (!validIdSet.contains(treatyId)) {
                removedTreatyIdList.add(treatyId);
            }
        }

        return removedTreatyIdList;
    }

    // 외부에서 가장 많이 쓸 핵심 메서드다.
    // 입력 설계 리스트를 검증해서 "살아남은 설계 리스트"만 반환한다.
    public static List<TreatyDesign> validateAndFilter(List<TreatyDesign> inputTreatyDesigns, int insuranceAge) {
        return validateAndCollect(inputTreatyDesigns, insuranceAge).getValidTreatyDesignList();
    }

    // 제거 사유까지 보고 싶을 때 사용하는 메서드다.
    // key   : 제거된 특약 id
    // value : 해당 특약이 제거된 이유 목록
    public static Map<Integer, List<String>> findRemovedTreatyReasonMap(List<TreatyDesign> inputTreatyDesigns, int insuranceAge) {
        return validateAndCollect(inputTreatyDesigns, insuranceAge).getRemovedReasonMap();
    }

    // 이 메서드가 실질적인 엔진 본체다.
    // 왜 validateAndCollect 라는 이름이냐면,
    // "살아남은 특약"과 "제거 사유"를 한 번에 계산해 둘 다 들고 나오기 때문이다.
    private static ValidationResult validateAndCollect(List<TreatyDesign> inputTreatyDesigns, int insuranceAge) {
        // workingList는 현재 라운드에서 아직 살아 있다고 간주하는 특약 목록이다.
        // while 루프가 반복될 때마다 여기서 제거가 일어난다.
        List<TreatyDesign> workingList = new ArrayList<TreatyDesign>(dedupeTreaties(inputTreatyDesigns));

        // 제거 사유는 중복 없이, 입력 순서를 최대한 유지해서 보고 싶어서 LinkedHashSet을 쓴다.
        Map<Integer, LinkedHashSet<String>> removedReasonSetMap = new LinkedHashMap<Integer, LinkedHashSet<String>>();

        // changed = true 로 시작하는 이유는 최소 1번은 룰 검사를 돌리기 위해서다.
        boolean changed = true;

        // 룰은 연쇄적으로 영향을 준다.
        // 예를 들어 A가 제거되면, A가 필수였던 B도 제거될 수 있다.
        // 그래서 "더 이상 제거되는 것이 없을 때까지" 반복한다.
        while (changed) {
            // 이번 라운드가 시작되면 일단 변화가 없다고 놓고 시작한다.
            changed = false;

            // removedThisRound는 "이번 한 바퀴에서 제거 확정된 특약들"이다.
            // 실제 삭제는 마지막 7단계에서 한꺼번에 처리한다.
            Set<Integer> removedThisRound = new LinkedHashSet<Integer>();

            // aliveMap은 "현재 살아 있는 특약을 id로 바로 찾기 위한 맵"이다.
            // mandatory / amount rule 검사 때 자주 필요하므로 매 라운드 초반에 한 번 만든다.
            Map<Integer, TreatyDesign> aliveMap = toAliveMap(workingList);
            int i;

            // 1. 없는 특약 제거
            for (i = 0; i < workingList.size(); i++) {
                TreatyDesign design = workingList.get(i);

                // enum에서 못 찾는 id는 시스템이 이해할 수 없는 특약이므로 바로 제거 후보에 넣는다.
                if (TreatyEnum.getById(design.getTreatyId()) == null) {
                    markRemoved(removedThisRound, removedReasonSetMap, design.getTreatyId(), "UNKNOWN_TREATY");
                }
            }

            // 2. 가입나이 범위 벗어난 특약 제거
            for (i = 0; i < workingList.size(); i++) {
                TreatyDesign design = workingList.get(i);
                int treatyId = design.getTreatyId();
                AgeRule ageRule;

                // 이미 이번 라운드에서 제거하기로 한 특약이면 다음 검사는 생략한다.
                if (removedThisRound.contains(Integer.valueOf(treatyId))) {
                    continue;
                }

                // 나이 룰 자체가 없는 특약은 나이 검사를 하지 않는다.
                ageRule = AGE_RULES.get(Integer.valueOf(treatyId));
                if (ageRule == null) {
                    continue;
                }

                // 보험나이가 허용 구간 밖이면 제거한다.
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

                // 이미 제거된 특약은 더 볼 필요가 없다.
                if (removedThisRound.contains(Integer.valueOf(treatyId))) {
                    continue;
                }

                // mandatory rule이 없으면 검사할 것이 없다.
                mandatoryIds = MANDATORY_RULES.get(Integer.valueOf(treatyId));
                if (mandatoryIds == null) {
                    continue;
                }

                // 빠진 필수 특약 id를 따로 모아두면 제거 사유를 더 읽기 쉽게 남길 수 있다.
                missingMandatoryIds = new ArrayList<Integer>();
                mandatoryIterator = mandatoryIds.iterator();
                while (mandatoryIterator.hasNext()) {
                    Integer requiredId = mandatoryIterator.next();

                    // aliveMap에 없거나,
                    // 이번 라운드에서 이미 제거 예정이면,
                    // 필수 특약이 없는 것으로 본다.
                    if (!aliveMap.containsKey(requiredId) || removedThisRound.contains(requiredId)) {
                        missingMandatoryIds.add(requiredId);
                    }
                }

                // 하나라도 빠졌다면 현재 특약은 유지할 수 없다.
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

                // 배타 규칙의 key가 이미 제거될 예정이면
                // key가 "살아 있다"는 전제가 깨지므로 value 제거를 하지 않는다.
                if (removedThisRound.contains(keyId)) {
                    continue;
                }

                // key에 대한 배타 규칙이 없다면 스킵한다.
                exclusiveTargets = EXCLUSIVE_RULES.get(keyId);
                if (exclusiveTargets == null) {
                    continue;
                }

                targetIterator = exclusiveTargets.iterator();
                while (targetIterator.hasNext()) {
                    Integer targetId = targetIterator.next();

                    // target이 현재 살아 있고 아직 제거 예정이 아니면 제거 후보로 올린다.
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

                // 이미 제거 대상이면 다른 규칙은 더 안 본다.
                if (removedThisRound.contains(Integer.valueOf(treatyId))) {
                    continue;
                }

                // 금액 의존 룰이 없는 특약은 이 단계에서 건드리지 않는다.
                amountRule = MIN_JOIN_AMOUNT_RULES.get(Integer.valueOf(treatyId));
                if (amountRule == null) {
                    continue;
                }

                // 기준 특약을 살아 있는 목록에서 찾는다.
                requiredDesign = aliveMap.get(Integer.valueOf(amountRule.getRequiredTreatyId()));

                // 기준 특약 자체가 없거나 이번 라운드에 제거될 예정이면
                // 현재 특약은 성립할 수 없다.
                if (requiredDesign == null || removedThisRound.contains(Integer.valueOf(amountRule.getRequiredTreatyId()))) {
                    markRemoved(
                            removedThisRound,
                            removedReasonSetMap,
                            treatyId,
                            "AMOUNT_REQUIRED_TREATY_MISSING(" + amountRule.getRequiredTreatyId() + ")"
                    );
                    continue;
                }

                // 기준 특약이 있더라도 가입금액이 기준보다 작으면 제거한다.
                if (toLong(requiredDesign.getJoinAmount()) < toLong(amountRule.getMinJoinAmount())) {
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

            // 이번 라운드에서 이미 제거된 특약들의 그룹명을 모은다.
            while (removedIterator.hasNext()) {
                TreatyEnum treatyEnum = TreatyEnum.getById(removedIterator.next().intValue());
                if (treatyEnum != null) {
                    removedGroupNames.add(treatyEnum.getPlanSimpleName());
                }
            }

            // 그룹 연쇄 제거는 "이번 라운드에서 제거된 특약의 그룹"에 대해서만 수행한다.
            if (!removedGroupNames.isEmpty()) {
                for (i = 0; i < workingList.size(); i++) {
                    TreatyDesign design = workingList.get(i);
                    Integer treatyId = Integer.valueOf(design.getTreatyId());
                    TreatyEnum treatyEnum;
                    String groupName;

                    // 이미 제거 대상이면 중복 처리하지 않는다.
                    if (removedThisRound.contains(treatyId)) {
                        continue;
                    }

                    // 혹시 없는 특약이면 그룹 정보도 못 얻으므로 스킵한다.
                    treatyEnum = TreatyEnum.getById(design.getTreatyId());
                    if (treatyEnum == null) {
                        continue;
                    }

                    // 이번 라운드에 제거된 특약과 같은 그룹이면 같이 제거한다.
                    groupName = treatyEnum.getPlanSimpleName();
                    if (removedGroupNames.contains(groupName)) {
                        markRemoved(removedThisRound, removedReasonSetMap, treatyId.intValue(), "GROUP_CHAIN(" + groupName + ")");
                    }
                }
            }

            // 7. 실제 제거
            if (!removedThisRound.isEmpty()) {
                // 검사가 모두 끝난 뒤에 iterator.remove()로 실제 목록에서 제거한다.
                // 순회 중 바로 remove하지 않은 이유는
                // "이번 라운드에 어떤 것들이 제거되는지"를 먼저 다 모아야
                // 그룹 연쇄 제거까지 안정적으로 계산할 수 있기 때문이다.
                Iterator<TreatyDesign> iterator = workingList.iterator();
                while (iterator.hasNext()) {
                    TreatyDesign design = iterator.next();
                    if (removedThisRound.contains(Integer.valueOf(design.getTreatyId()))) {
                        iterator.remove();
                    }
                }

                // 하나라도 제거됐으면 다음 라운드에서 다시 검증해야 한다.
                changed = true;
            }
        }

        // while 루프가 끝났다는 뜻은 더 이상 제거할 특약이 없다는 뜻이다.
        // 이제 살아남은 목록과 제거 사유 맵을 묶어서 반환한다.
        return new ValidationResult(copyTreatyList(workingList), toReasonMap(removedReasonSetMap));
    }

    // "이 특약은 제거되었다"는 사실과 사유를 공통 방식으로 적재하는 헬퍼다.
    private static void markRemoved(Set<Integer> removedThisRound,
                                    Map<Integer, LinkedHashSet<String>> removedReasonSetMap,
                                    int treatyId,
                                    String reason) {
        Integer key = Integer.valueOf(treatyId);
        LinkedHashSet<String> reasonSet = removedReasonSetMap.get(key);

        // 이번 라운드 제거 목록에 넣는다.
        removedThisRound.add(key);

        // 아직 사유 Set이 없으면 새로 만든다.
        if (reasonSet == null) {
            reasonSet = new LinkedHashSet<String>();
            removedReasonSetMap.put(key, reasonSet);
        }

        // 같은 사유가 중복 기록되지 않게 Set에 넣는다.
        reasonSet.add(reason);
    }

    // 같은 특약 id가 여러 번 들어온 경우 첫 번째 것만 유지한다.
    // 요구사항에서 "중복 id는 첫 번째 것만 유지"라고 했기 때문에 이 전처리가 중요하다.
    private static List<TreatyDesign> dedupeTreaties(List<TreatyDesign> inputTreatyDesigns) {
        Map<Integer, TreatyDesign> dedupedMap = new LinkedHashMap<Integer, TreatyDesign>();
        List<TreatyDesign> result = new ArrayList<TreatyDesign>();
        int i;

        // null 또는 빈 리스트면 그대로 빈 결과를 반환한다.
        if (inputTreatyDesigns == null || inputTreatyDesigns.isEmpty()) {
            return result;
        }

        // putIfAbsent가 없는 Java 6 스타일이라 containsKey 후 put으로 처리한다.
        for (i = 0; i < inputTreatyDesigns.size(); i++) {
            TreatyDesign design = inputTreatyDesigns.get(i);
            Integer treatyId = Integer.valueOf(design.getTreatyId());
            if (!dedupedMap.containsKey(treatyId)) {
                dedupedMap.put(treatyId, design);
            }
        }

        // LinkedHashMap을 썼기 때문에 입력 순서가 유지된 상태로 values를 꺼낼 수 있다.
        result.addAll(dedupedMap.values());
        return result;
    }

    // 현재 살아 있는 특약을 id로 빠르게 찾기 위한 맵을 만든다.
    private static Map<Integer, TreatyDesign> toAliveMap(List<TreatyDesign> workingList) {
        Map<Integer, TreatyDesign> aliveMap = new LinkedHashMap<Integer, TreatyDesign>();
        int i;

        // workingList 자체는 중복이 거의 없지만,
        // 안전하게 첫 번째 id만 맵에 넣는 방식으로 유지한다.
        for (i = 0; i < workingList.size(); i++) {
            TreatyDesign design = workingList.get(i);
            Integer treatyId = Integer.valueOf(design.getTreatyId());
            if (!aliveMap.containsKey(treatyId)) {
                aliveMap.put(treatyId, design);
            }
        }

        return aliveMap;
    }

    // 내부에서는 Set으로 들고 있던 제거 사유를,
    // 외부에서 보기 좋은 List 형태로 바꿔준다.
    private static Map<Integer, List<String>> toReasonMap(Map<Integer, LinkedHashSet<String>> removedReasonSetMap) {
        Map<Integer, List<String>> removedReasonMap = new LinkedHashMap<Integer, List<String>>();
        Iterator<Map.Entry<Integer, LinkedHashSet<String>>> iterator = removedReasonSetMap.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<Integer, LinkedHashSet<String>> entry = iterator.next();
            removedReasonMap.put(entry.getKey(), new ArrayList<String>(entry.getValue()));
        }

        return removedReasonMap;
    }

    // 외부로 내보내기 전에 한 번 복사해서 반환한다.
    // 내부 workingList 참조를 그대로 넘기지 않으려는 의도다.
    private static List<TreatyDesign> copyTreatyList(List<TreatyDesign> source) {
        return new ArrayList<TreatyDesign>(source);
    }

    // 가입금액은 입력/룰 정의를 모두 String으로 통일하되,
    // 비교가 필요할 때만 숫자로 바꿔서 처리한다.
    // null, 공백, 숫자 아님 같은 값은 0으로 간주해서 엔진이 죽지 않게 한다.
    private static long toLong(String value) {
        if (value == null) {
            return 0L;
        }

        value = value.trim();
        if ("".equals(value)) {
            return 0L;
        }

        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    // Java 6에는 Set.of(...)가 없기 때문에
    // 예제 룰 데이터를 짧게 쓰려고 작은 헬퍼를 직접 만들었다.
    private static Set<Integer> setOf(int value1) {
        Set<Integer> set = new LinkedHashSet<Integer>();
        set.add(Integer.valueOf(value1));
        return set;
    }

    // 값 2개짜리 Set 생성 헬퍼다.
    private static Set<Integer> setOf(int value1, int value2) {
        Set<Integer> set = new LinkedHashSet<Integer>();
        set.add(Integer.valueOf(value1));
        set.add(Integer.valueOf(value2));
        return set;
    }

    // 값 3개짜리 Set 생성 헬퍼다.
    private static Set<Integer> setOf(int value1, int value2, int value3) {
        Set<Integer> set = new LinkedHashSet<Integer>();
        set.add(Integer.valueOf(value1));
        set.add(Integer.valueOf(value2));
        set.add(Integer.valueOf(value3));
        return set;
    }

    // 아래 3개 메서드는 "기존 main의 대표 케이스 외에"
    // 다른 패턴도 손쉽게 눈으로 검증하려고 만든 샘플 러너다.
    // 핵심은 다음 3가지를 같이 보는 것이다.
    // 1. 내가 예상한 제거 개수와 실제 제거 개수가 같은가
    // 2. 어떤 특약이 왜 제거됐는가
    // 3. 생각하지 못한 연쇄 제거가 새어 나오지 않았는가
    private static void runAdditionalCases() {
        runCaseNoRemoval();
        runCaseAmountAndGroupChain();
        runCaseAgeOnlyPartialRemoval();
    }

    // 이 케이스는 "아무도 제거되지 않아야 한다"는 기준 케이스다.
    // 이런 케이스가 있어야 룰 엔진이 불필요하게 특약을 잘못 지우는지 확인할 수 있다.
    private static void runCaseNoRemoval() {
        List<TreatyDesign> inputTreatyDesigns = new ArrayList<TreatyDesign>();

        inputTreatyDesigns.add(new TreatyDesign(0, "1500"));
        inputTreatyDesigns.add(new TreatyDesign(10, "500"));
        inputTreatyDesigns.add(new TreatyDesign(40, "100"));
        inputTreatyDesigns.add(new TreatyDesign(42, "500"));
        inputTreatyDesigns.add(new TreatyDesign(30, "100"));

        printCaseResult(
                "CASE-1 NO REMOVAL",
                "예상: 5개 중 0개 제거, 모두 생존해야 한다.",
                inputTreatyDesigns,
                40,
                0
        );
    }

    // 이 케이스는 가입금액 의존 룰 + 그룹 연쇄 제거가 같이 도는지 보기 위한 케이스다.
    // 41은 2번 특약이 없어서 먼저 제거되고,
    // 41이 속한 AMOUNT_DEP 그룹 때문에 40도 같이 제거되는지 확인한다.
    private static void runCaseAmountAndGroupChain() {
        List<TreatyDesign> inputTreatyDesigns = new ArrayList<TreatyDesign>();

        inputTreatyDesigns.add(new TreatyDesign(0, "1500"));
        inputTreatyDesigns.add(new TreatyDesign(10, "500"));
        inputTreatyDesigns.add(new TreatyDesign(40, "100"));
        inputTreatyDesigns.add(new TreatyDesign(41, "100"));

        printCaseResult(
                "CASE-2 AMOUNT + GROUP CHAIN",
                "예상: 4개 중 2개 제거. 41은 기준 특약 누락으로 제거, 40은 같은 그룹 연쇄 제거로 빠져야 한다.",
                inputTreatyDesigns,
                40,
                2
        );
    }

    // 이 케이스는 나이 조건만으로 일부 특약이 제거되는지 보기 위한 케이스다.
    // 복잡한 필수/배타 영향 없이도 age rule이 명확하게 동작하는지 확인하기 좋다.
    private static void runCaseAgeOnlyPartialRemoval() {
        List<TreatyDesign> inputTreatyDesigns = new ArrayList<TreatyDesign>();

        inputTreatyDesigns.add(new TreatyDesign(2, "1000"));
        inputTreatyDesigns.add(new TreatyDesign(3, "1000"));
        inputTreatyDesigns.add(new TreatyDesign(11, "500"));
        inputTreatyDesigns.add(new TreatyDesign(30, "100"));

        printCaseResult(
                "CASE-3 AGE PARTIAL REMOVAL",
                "예상: 4개 중 3개 제거. 2, 3, 11은 나이 초과로 제거되고 30은 살아남아야 한다.",
                inputTreatyDesigns,
                58,
                3
        );
    }

    // 케이스별 결과를 같은 포맷으로 출력해 주는 공통 메서드다.
    // 사람이 로그를 읽을 때 예상과 실제를 바로 비교할 수 있게 만든다.
    private static void printCaseResult(String caseName,
                                        String expectation,
                                        List<TreatyDesign> inputTreatyDesigns,
                                        int insuranceAge,
                                        int expectedRemovedCount) {
        List<Integer> removedTreatyIdList = findRemovedTreatyIdList(inputTreatyDesigns, insuranceAge);
        Map<Integer, List<String>> removedReasonMap = findRemovedTreatyReasonMap(inputTreatyDesigns, insuranceAge);
        List<TreatyDesign> validTreatyDesignList = validateAndFilter(inputTreatyDesigns, insuranceAge);
        boolean countMatched = removedTreatyIdList.size() == expectedRemovedCount;

        System.out.println("");
        System.out.println("========== " + caseName + " ==========");
        System.out.println("expectation = " + expectation);
        System.out.println("insuranceAge = " + insuranceAge);
        System.out.println("inputTreatyDesignList = " + inputTreatyDesigns);
        System.out.println("expectedRemovedCount = " + expectedRemovedCount);
        System.out.println("actualRemovedCount = " + removedTreatyIdList.size());
        System.out.println("countMatched = " + countMatched);
        System.out.println("removedTreatyIdList = " + removedTreatyIdList);
        System.out.println("removedReasonMap = " + removedReasonMap);
        System.out.println("validTreatyDesignList = " + validTreatyDesignList);
    }

    // main은 이 파일만 단독으로 실행해서 룰을 눈으로 검증할 수 있게 넣어둔 샘플 실행 코드다.
    public static void main(String[] args) {
        List<TreatyDesign> inputTreatyDesigns = new ArrayList<TreatyDesign>();
        int insuranceAge = 58;

        // 테스트 입력을 순서대로 적재한다.
        inputTreatyDesigns.add(new TreatyDesign(0, "1500"));
        inputTreatyDesigns.add(new TreatyDesign(1, "1000"));
        inputTreatyDesigns.add(new TreatyDesign(2, "1000"));
        inputTreatyDesigns.add(new TreatyDesign(3, "1000"));
        inputTreatyDesigns.add(new TreatyDesign(10, "500"));
        inputTreatyDesigns.add(new TreatyDesign(11, "500"));
        inputTreatyDesigns.add(new TreatyDesign(40, "100"));
        inputTreatyDesigns.add(new TreatyDesign(41, "100"));
        inputTreatyDesigns.add(new TreatyDesign(999, "100"));

        // 제거 id, 제거 사유, 최종 생존 리스트를 같이 찍어보면
        // 룰이 기대한 순서대로 동작했는지 빠르게 검증할 수 있다.
        System.out.println("removedTreatyIdList = " + findRemovedTreatyIdList(inputTreatyDesigns, insuranceAge));
        System.out.println("removedReasonMap = " + findRemovedTreatyReasonMap(inputTreatyDesigns, insuranceAge));
        System.out.println("validTreatyDesignList = " + validateAndFilter(inputTreatyDesigns, insuranceAge));

        // 기존 대표 케이스 출력 뒤에 추가 검증 케이스들도 이어서 실행한다.
        runAdditionalCases();
    }

    // TreatyDesign은 화면/호출부에서 들어오는 "설계 특약 1건"을 표현하는 단순 모델이다.
    public static final class TreatyDesign {
        private final int treatyId;
        private final String joinAmount;

        public TreatyDesign(int treatyId, String joinAmount) {
            this.treatyId = treatyId;
            this.joinAmount = joinAmount;
        }

        public int getTreatyId() {
            return treatyId;
        }

        public String getJoinAmount() {
            return joinAmount;
        }

        // 디버깅이나 로그에서 읽기 편하게 문자열 형태를 정의해 둔다.
        public String toString() {
            return "TreatyDesign{treatyId=" + treatyId + ", joinAmount=" + joinAmount + "}";
        }
    }

    // "어떤 기준 특약이 얼마 이상이어야 하는가"를 표현하는 룰 모델이다.
    public static final class AmountRule {
        private final int requiredTreatyId;
        private final String minJoinAmount;

        public AmountRule(int requiredTreatyId, String minJoinAmount) {
            this.requiredTreatyId = requiredTreatyId;
            this.minJoinAmount = minJoinAmount;
        }

        public int getRequiredTreatyId() {
            return requiredTreatyId;
        }

        public String getMinJoinAmount() {
            return minJoinAmount;
        }
    }

    // 특약별 허용 나이 범위를 표현하는 룰 모델이다.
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

    // 검증 엔진이 한 번에 계산한 최종 결과 묶음이다.
    // validTreatyDesignList : 살아남은 특약들
    // removedReasonMap      : 제거된 특약과 그 이유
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
