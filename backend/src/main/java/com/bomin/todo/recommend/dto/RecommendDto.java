package com.bomin.todo.recommend.dto;

import com.bomin.todo.recommend.model.RecommendPlan;

import java.util.ArrayList;
import java.util.List;

public final class RecommendDto {
    private RecommendDto() {
    }

    public static class SearchRequest {
        private String birth;
        private Integer age;
        private String gender;
        private String payType;
        private String focusType;

        public String getBirth() { return birth; }
        public void setBirth(String birth) { this.birth = birth; }
        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        public String getPayType() { return payType; }
        public void setPayType(String payType) { this.payType = payType; }
        public String getFocusType() { return focusType; }
        public void setFocusType(String focusType) { this.focusType = focusType; }
    }

    public static class AdminSearch {
        private String versionNo;
        private String useYn;
        private String productType;
        private String gender;
        private Integer age;
        private Integer ageFrom;
        private Integer ageTo;
        private String payType;
        private String focusType;
        private Integer planNo;
        private String treatyCode;
        private String treatyName;

        public String getVersionNo() { return versionNo; }
        public void setVersionNo(String versionNo) { this.versionNo = versionNo; }
        public String getUseYn() { return useYn; }
        public void setUseYn(String useYn) { this.useYn = useYn; }
        public String getProductType() { return productType; }
        public void setProductType(String productType) { this.productType = productType; }
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }
        public Integer getAgeFrom() { return ageFrom; }
        public void setAgeFrom(Integer ageFrom) { this.ageFrom = ageFrom; }
        public Integer getAgeTo() { return ageTo; }
        public void setAgeTo(Integer ageTo) { this.ageTo = ageTo; }
        public String getPayType() { return payType; }
        public void setPayType(String payType) { this.payType = payType; }
        public String getFocusType() { return focusType; }
        public void setFocusType(String focusType) { this.focusType = focusType; }
        public Integer getPlanNo() { return planNo; }
        public void setPlanNo(Integer planNo) { this.planNo = planNo; }
        public String getTreatyCode() { return treatyCode; }
        public void setTreatyCode(String treatyCode) { this.treatyCode = treatyCode; }
        public String getTreatyName() { return treatyName; }
        public void setTreatyName(String treatyName) { this.treatyName = treatyName; }
    }

    public static class TreatyInput {
        private String treatyCode;
        private Long joinAmount;

        public String getTreatyCode() { return treatyCode; }
        public void setTreatyCode(String treatyCode) { this.treatyCode = treatyCode; }
        public Long getJoinAmount() { return joinAmount; }
        public void setJoinAmount(Long joinAmount) { this.joinAmount = joinAmount; }
    }

    public static class PlanItem {
        private Integer planNo;
        private String planName;
        private List<TreatyInput> treatyList = new ArrayList<TreatyInput>();

        public Integer getPlanNo() { return planNo; }
        public void setPlanNo(Integer planNo) { this.planNo = planNo; }
        public String getPlanName() { return planName; }
        public void setPlanName(String planName) { this.planName = planName; }
        public List<TreatyInput> getTreatyList() { return treatyList; }
        public void setTreatyList(List<TreatyInput> treatyList) { this.treatyList = treatyList; }
    }

    public static class PlanResponse {
        private String versionNo;
        private String productType;
        private String gender;
        private Integer ageFrom;
        private Integer ageTo;
        private String payType;
        private String focusType;
        private List<PlanItem> planList = new ArrayList<PlanItem>();

        public String getVersionNo() { return versionNo; }
        public void setVersionNo(String versionNo) { this.versionNo = versionNo; }
        public String getProductType() { return productType; }
        public void setProductType(String productType) { this.productType = productType; }
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        public Integer getAgeFrom() { return ageFrom; }
        public void setAgeFrom(Integer ageFrom) { this.ageFrom = ageFrom; }
        public Integer getAgeTo() { return ageTo; }
        public void setAgeTo(Integer ageTo) { this.ageTo = ageTo; }
        public String getPayType() { return payType; }
        public void setPayType(String payType) { this.payType = payType; }
        public String getFocusType() { return focusType; }
        public void setFocusType(String focusType) { this.focusType = focusType; }
        public List<PlanItem> getPlanList() { return planList; }
        public void setPlanList(List<PlanItem> planList) { this.planList = planList; }
    }

    public static class CaseCount {
        private int product106;
        private int product109;

        public int getProduct106() { return product106; }
        public void setProduct106(int product106) { this.product106 = product106; }
        public int getProduct109() { return product109; }
        public void setProduct109(int product109) { this.product109 = product109; }
    }

    public static class ValidationError {
        private int row;
        private String column;
        private String reason;

        public ValidationError() {
        }

        public ValidationError(int row, String column, String reason) {
            this.row = row;
            this.column = column;
            this.reason = reason;
        }

        public int getRow() { return row; }
        public void setRow(int row) { this.row = row; }
        public String getColumn() { return column; }
        public void setColumn(String column) { this.column = column; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    public static class ValidationResult {
        private boolean valid;
        private int rowCount;
        private CaseCount caseCount = new CaseCount();
        private List<ValidationError> errors = new ArrayList<ValidationError>();

        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
        public int getRowCount() { return rowCount; }
        public void setRowCount(int rowCount) { this.rowCount = rowCount; }
        public CaseCount getCaseCount() { return caseCount; }
        public void setCaseCount(CaseCount caseCount) { this.caseCount = caseCount; }
        public List<ValidationError> getErrors() { return errors; }
        public void setErrors(List<ValidationError> errors) { this.errors = errors; }
    }

    public static class UploadResult extends ValidationResult {
        private String versionNo;
        private int savedCount;

        public String getVersionNo() { return versionNo; }
        public void setVersionNo(String versionNo) { this.versionNo = versionNo; }
        public int getSavedCount() { return savedCount; }
        public void setSavedCount(int savedCount) { this.savedCount = savedCount; }
    }

    public static class ErrorResponse {
        private String message;
        private List<ValidationError> errors = new ArrayList<ValidationError>();

        public ErrorResponse(String message, List<ValidationError> errors) {
            this.message = message;
            this.errors = errors;
        }

        public String getMessage() { return message; }
        public List<ValidationError> getErrors() { return errors; }
    }

    public static ValidationResult createResult(List<RecommendPlan> rows, List<ValidationError> errors, int count106, int count109) {
        CaseCount count = new CaseCount();
        count.setProduct106(count106);
        count.setProduct109(count109);

        ValidationResult result = new ValidationResult();
        result.setValid(errors.isEmpty());
        result.setRowCount(rows.size());
        result.setCaseCount(count);
        result.setErrors(errors);
        return result;
    }
}
