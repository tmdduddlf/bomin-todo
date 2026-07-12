package com.bomin.todo.recommend.model;

import java.time.LocalDateTime;

public class RecommendPlan {
    private Long planRowId;
    private String versionNo;
    private String useYn;
    private String productType;
    private String gender;
    private Integer ageFrom;
    private Integer ageTo;
    private String payType;
    private String focusType;
    private Integer planNo;
    private String planName;
    private Integer sortNo;
    private String treatyCode;
    private String treatyName;
    private Long joinAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int excelRow;

    public Long getPlanRowId() { return planRowId; }
    public void setPlanRowId(Long planRowId) { this.planRowId = planRowId; }
    public String getVersionNo() { return versionNo; }
    public void setVersionNo(String versionNo) { this.versionNo = versionNo; }
    public String getUseYn() { return useYn; }
    public void setUseYn(String useYn) { this.useYn = useYn; }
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
    public Integer getPlanNo() { return planNo; }
    public void setPlanNo(Integer planNo) { this.planNo = planNo; }
    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }
    public Integer getSortNo() { return sortNo; }
    public void setSortNo(Integer sortNo) { this.sortNo = sortNo; }
    public String getTreatyCode() { return treatyCode; }
    public void setTreatyCode(String treatyCode) { this.treatyCode = treatyCode; }
    public String getTreatyName() { return treatyName; }
    public void setTreatyName(String treatyName) { this.treatyName = treatyName; }
    public Long getJoinAmount() { return joinAmount; }
    public void setJoinAmount(Long joinAmount) { this.joinAmount = joinAmount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public int getExcelRow() { return excelRow; }
    public void setExcelRow(int excelRow) { this.excelRow = excelRow; }
}
