package com.bomin.todo.recommend.service;

import com.bomin.todo.recommend.dto.RecommendDto.ValidationError;
import com.bomin.todo.recommend.model.RecommendPlan;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class RecommendValidator {
    private static final Set<String> USE_VALUES = new HashSet<String>(Arrays.asList("Y", "N"));
    private static final Set<String> PRODUCT_VALUES = new HashSet<String>(Arrays.asList("106", "109"));
    private static final Set<String> GENDER_VALUES = new HashSet<String>(Arrays.asList("M", "F", "A"));
    private static final Set<String> PAY_VALUES = new HashSet<String>(Arrays.asList("LOW", "MID", "HIGH"));
    private static final Set<String> FOCUS_VALUES = new HashSet<String>(Arrays.asList("CANCER", "BRAIN_HEART", "CARE", "BALANCED"));

    public List<ValidationError> validate(List<RecommendPlan> rows, boolean checkCount) {
        List<ValidationError> errors = new ArrayList<ValidationError>();
        Map<String, List<RecommendPlan>> caseMap = new HashMap<String, List<RecommendPlan>>();

        for (RecommendPlan row : rows) {
            validateRow(row, errors);
            String caseKey = getCaseKey(row);
            List<RecommendPlan> caseRows = caseMap.get(caseKey);
            if (caseRows == null) {
                caseRows = new ArrayList<RecommendPlan>();
                caseMap.put(caseKey, caseRows);
            }
            caseRows.add(row);
        }

        validateCases(caseMap, errors);
        validateOverlap(caseMap, errors);

        if (checkCount) {
            addCountError(rows, "106", errors);
            addCountError(rows, "109", errors);
        }
        return errors;
    }

    public int countCase(List<RecommendPlan> rows, String productType) {
        Set<String> keys = new HashSet<String>();
        for (RecommendPlan row : rows) {
            if (!productType.equals(row.getProductType())) {
                continue;
            }
            if (!"Y".equals(row.getUseYn())) {
                continue;
            }
            keys.add(getCaseKey(row));
        }
        return keys.size();
    }

    public List<ValidationError> validateOne(RecommendPlan row, List<RecommendPlan> oldRows) {
        List<ValidationError> errors = new ArrayList<ValidationError>();
        validateRow(row, errors);
        for (RecommendPlan oldRow : oldRows) {
            if (row.getPlanRowId() != null && same(row.getPlanRowId(), oldRow.getPlanRowId())) {
                continue;
            }
            if (samePlan(row, oldRow)) {
                if (same(row.getTreatyCode(), oldRow.getTreatyCode())) {
                    add(row, "treatyCode", "같은 설계에서 특약코드가 중복됩니다.", errors);
                }
                if (same(row.getSortNo(), oldRow.getSortNo())) {
                    add(row, "sortNo", "같은 설계에서 정렬순서가 중복됩니다.", errors);
                }
                if (!same(row.getPlanName(), oldRow.getPlanName())) {
                    add(row, "planName", "같은 설계의 planName은 같아야 합니다.", errors);
                }
            }
            if (sameOverlapGroup(row, oldRow) && !sameCase(row, oldRow)) {
                if (!hasAge(row) || !hasAge(oldRow)) {
                    continue;
                }
                boolean overlap = row.getAgeFrom() <= oldRow.getAgeTo()
                        && oldRow.getAgeFrom() <= row.getAgeTo();
                if (overlap) {
                    add(row, "ageFrom", "같은 조건의 나이 범위가 겹칩니다.", errors);
                }
            }
        }
        return errors;
    }

    private void validateRow(RecommendPlan row, List<ValidationError> errors) {
        require(row, row.getVersionNo(), "versionNo", errors);
        allow(row, row.getUseYn(), "useYn", USE_VALUES, errors);
        allow(row, row.getProductType(), "productType", PRODUCT_VALUES, errors);
        allow(row, row.getGender(), "gender", GENDER_VALUES, errors);
        allow(row, row.getPayType(), "payType", PAY_VALUES, errors);
        allow(row, row.getFocusType(), "focusType", FOCUS_VALUES, errors);
        require(row, row.getTreatyCode(), "treatyCode", errors);

        if (row.getPlanNo() == null || (row.getPlanNo() != 1 && row.getPlanNo() != 2)) {
            add(row, "planNo", "1 또는 2만 입력할 수 있습니다.", errors);
        }
        if (row.getSortNo() == null || row.getSortNo() <= 0) {
            add(row, "sortNo", "1보다 큰 정렬순서가 필요합니다.", errors);
        }
        if (row.getJoinAmount() == null || row.getJoinAmount() <= 0) {
            add(row, "joinAmount", "가입금액은 0보다 커야 합니다.", errors);
        }
        validateAge(row, errors);
    }

    private void validateAge(RecommendPlan row, List<ValidationError> errors) {
        Integer from = row.getAgeFrom();
        Integer to = row.getAgeTo();
        if (from == null || to == null) {
            add(row, "ageFrom", "시작·종료 나이가 필요합니다.", errors);
            return;
        }
        if (from > to) {
            add(row, "ageFrom", "시작 나이는 종료 나이보다 클 수 없습니다.", errors);
        }
        if ("106".equals(row.getProductType()) && (from < 15 || to > 40)) {
            add(row, "ageFrom", "상품 106은 15세~40세만 가능합니다.", errors);
        }
        if ("109".equals(row.getProductType()) && (from < 41 || to > 80)) {
            add(row, "ageFrom", "상품 109는 41세~80세만 가능합니다.", errors);
        }
    }

    private void validateCases(Map<String, List<RecommendPlan>> caseMap, List<ValidationError> errors) {
        for (List<RecommendPlan> rows : caseMap.values()) {
            Set<Integer> planSet = new HashSet<Integer>();
            Map<Integer, Set<String>> codeMap = new HashMap<Integer, Set<String>>();
            Map<Integer, Set<Integer>> sortMap = new HashMap<Integer, Set<Integer>>();
            Map<Integer, String> nameMap = new HashMap<Integer, String>();
            Map<Integer, String> useMap = new HashMap<Integer, String>();

            for (RecommendPlan row : rows) {
                Integer planNo = row.getPlanNo();
                planSet.add(planNo);
                checkName(row, nameMap, errors);
                checkUse(row, useMap, errors);
                checkDuplicate(row, codeMap, sortMap, errors);
            }
            RecommendPlan first = rows.get(0);
            if (!planSet.contains(1) || !planSet.contains(2)) {
                add(first, "planNo", "추천 케이스에는 설계 1과 2가 모두 필요합니다.", errors);
            }
        }
    }

    private void checkUse(RecommendPlan row, Map<Integer, String> useMap, List<ValidationError> errors) {
        Integer planNo = row.getPlanNo();
        String oldUseYn = useMap.get(planNo);
        if (oldUseYn == null) {
            useMap.put(planNo, row.getUseYn());
            return;
        }
        if (!same(oldUseYn, row.getUseYn())) {
            add(row, "useYn", "같은 설계의 useYn은 같아야 합니다.", errors);
        }
    }

    private void checkName(RecommendPlan row, Map<Integer, String> nameMap, List<ValidationError> errors) {
        Integer planNo = row.getPlanNo();
        String oldName = nameMap.get(planNo);
        if (oldName == null) {
            nameMap.put(planNo, row.getPlanName());
            return;
        }
        if (!same(oldName, row.getPlanName())) {
            add(row, "planName", "같은 설계의 planName은 같아야 합니다.", errors);
        }
    }

    private void checkDuplicate(RecommendPlan row,
                                Map<Integer, Set<String>> codeMap,
                                Map<Integer, Set<Integer>> sortMap,
                                List<ValidationError> errors) {
        Integer planNo = row.getPlanNo();
        Set<String> codes = codeMap.get(planNo);
        if (codes == null) {
            codes = new HashSet<String>();
            codeMap.put(planNo, codes);
        }
        Set<Integer> sorts = sortMap.get(planNo);
        if (sorts == null) {
            sorts = new HashSet<Integer>();
            sortMap.put(planNo, sorts);
        }
        if (!codes.add(row.getTreatyCode())) {
            add(row, "treatyCode", "같은 설계에서 특약코드가 중복됩니다.", errors);
        }
        if (!sorts.add(row.getSortNo())) {
            add(row, "sortNo", "같은 설계에서 정렬순서가 중복됩니다.", errors);
        }
    }

    private void validateOverlap(Map<String, List<RecommendPlan>> caseMap, List<ValidationError> errors) {
        List<RecommendPlan> cases = new ArrayList<RecommendPlan>();
        for (List<RecommendPlan> rows : caseMap.values()) {
            cases.add(rows.get(0));
        }
        for (int i = 0; i < cases.size(); i++) {
            RecommendPlan left = cases.get(i);
            for (int j = i + 1; j < cases.size(); j++) {
                RecommendPlan right = cases.get(j);
                if (!sameOverlapGroup(left, right)) {
                    continue;
                }
                if (!hasAge(left) || !hasAge(right)) {
                    continue;
                }
                if (left.getAgeFrom() <= right.getAgeTo() && right.getAgeFrom() <= left.getAgeTo()) {
                    add(right, "ageFrom", "같은 조건의 나이 범위가 겹칩니다.", errors);
                }
            }
        }
    }

    private boolean sameOverlapGroup(RecommendPlan left, RecommendPlan right) {
        return same(left.getVersionNo(), right.getVersionNo())
                && same(left.getProductType(), right.getProductType())
                && same(left.getGender(), right.getGender())
                && same(left.getPayType(), right.getPayType())
                && same(left.getFocusType(), right.getFocusType());
    }

    private boolean samePlan(RecommendPlan left, RecommendPlan right) {
        return sameCase(left, right) && same(left.getPlanNo(), right.getPlanNo());
    }

    private boolean sameCase(RecommendPlan left, RecommendPlan right) {
        return same(left.getVersionNo(), right.getVersionNo())
                && same(left.getProductType(), right.getProductType())
                && same(left.getGender(), right.getGender())
                && same(left.getAgeFrom(), right.getAgeFrom())
                && same(left.getAgeTo(), right.getAgeTo())
                && same(left.getPayType(), right.getPayType())
                && same(left.getFocusType(), right.getFocusType());
    }

    private boolean hasAge(RecommendPlan row) {
        return row.getAgeFrom() != null && row.getAgeTo() != null;
    }

    private void addCountError(List<RecommendPlan> rows, String productType, List<ValidationError> errors) {
        int count = countCase(rows, productType);
        if (count == 84) {
            return;
        }
        int rowNo = rows.isEmpty() ? 1 : rows.get(0).getExcelRow();
        errors.add(new ValidationError(rowNo, "productType", "상품 " + productType + " 활성 추천 케이스는 84개여야 합니다. 현재 " + count + "개입니다."));
    }

    private String getCaseKey(RecommendPlan row) {
        return value(row.getVersionNo()) + "|" + value(row.getProductType()) + "|"
                + value(row.getGender()) + "|" + value(row.getAgeFrom()) + "|"
                + value(row.getAgeTo()) + "|" + value(row.getPayType()) + "|"
                + value(row.getFocusType());
    }

    private void require(RecommendPlan row, String value, String column, List<ValidationError> errors) {
        if (value == null || value.trim().isEmpty()) {
            add(row, column, "필수값입니다.", errors);
        }
    }

    private void allow(RecommendPlan row, String value, String column, Set<String> values, List<ValidationError> errors) {
        require(row, value, column, errors);
        if (value != null && !values.contains(value)) {
            add(row, column, "허용되지 않은 값입니다: " + value, errors);
        }
    }

    private void add(RecommendPlan row, String column, String reason, List<ValidationError> errors) {
        errors.add(new ValidationError(row.getExcelRow(), column, reason));
    }

    private boolean same(Object left, Object right) {
        if (left == null) {
            return right == null;
        }
        return left.equals(right);
    }

    private String value(Object value) {
        return value == null ? "" : String.valueOf(value);
    }
}
