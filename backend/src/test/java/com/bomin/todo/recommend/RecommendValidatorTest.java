package com.bomin.todo.recommend;

import com.bomin.todo.recommend.dto.RecommendDto.ValidationError;
import com.bomin.todo.recommend.model.RecommendPlan;
import com.bomin.todo.recommend.service.RecommendValidator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecommendValidatorTest {
    @Test
    void caseCountUsesUniqueCustomerConditionInsteadOfTreatyRows() {
        RecommendValidator validator = new RecommendValidator();
        List<RecommendPlan> rows = new ArrayList<RecommendPlan>();

        for (int caseNo = 1; caseNo <= 84; caseNo++) {
            rows.add(createRow("106", caseNo, 1, "A" + caseNo));
            rows.add(createRow("106", caseNo, 1, "B" + caseNo));
            rows.add(createRow("106", caseNo, 2, "C" + caseNo));
            rows.add(createRow("109", caseNo, 1, "D" + caseNo));
            rows.add(createRow("109", caseNo, 2, "E" + caseNo));
        }

        assertEquals(84, validator.countCase(rows, "106"));
        assertEquals(84, validator.countCase(rows, "109"));
    }

    @Test
    void invalidAmountAndMissingSecondPlanAreReported() {
        RecommendValidator validator = new RecommendValidator();
        List<RecommendPlan> rows = new ArrayList<RecommendPlan>();
        RecommendPlan row = createRow("109", 1, 1, "MAIN");
        row.setJoinAmount(0L);
        rows.add(row);

        List<ValidationError> errors = validator.validate(rows, false);

        assertFalse(errors.isEmpty());
        assertTrue(hasColumn(errors, "joinAmount"));
        assertTrue(hasColumn(errors, "planNo"));
    }

    private boolean hasColumn(List<ValidationError> errors, String column) {
        for (ValidationError error : errors) {
            if (column.equals(error.getColumn())) {
                return true;
            }
        }
        return false;
    }

    private RecommendPlan createRow(String productType, int caseNo, int planNo, String treatyCode) {
        RecommendPlan row = new RecommendPlan();
        row.setExcelRow(caseNo + 1);
        row.setVersionNo("TEST_V1");
        row.setUseYn("Y");
        row.setProductType(productType);
        row.setGender("M");
        row.setAgeFrom("106".equals(productType) ? 15 : 41);
        row.setAgeTo("106".equals(productType) ? 40 : 80);
        row.setPayType("MID");
        row.setFocusType("CANCER_" + caseNo);
        row.setPlanNo(planNo);
        row.setPlanName(planNo == 1 ? "기본형" : "강화형");
        row.setSortNo(1);
        row.setTreatyCode(treatyCode);
        row.setTreatyName(treatyCode);
        row.setJoinAmount(10000000L);
        return row;
    }
}
