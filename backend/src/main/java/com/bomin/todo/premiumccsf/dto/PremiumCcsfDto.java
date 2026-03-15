package com.bomin.todo.premiumccsf.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PremiumCcsfDto {
    private PremiumCcsfDto() {
    }

    public static class BootRequestDto {
        private Long timestamp;
        private List<CcPresetDto> ccPresetList = new ArrayList<CcPresetDto>();

        public Long getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(Long timestamp) {
            this.timestamp = timestamp;
        }

        public List<CcPresetDto> getCcPresetList() {
            return ccPresetList;
        }

        public void setCcPresetList(List<CcPresetDto> ccPresetList) {
            this.ccPresetList = ccPresetList == null ? new ArrayList<CcPresetDto>() : ccPresetList;
        }
    }

    public static class CcPresetDto {
        private String ccCode;
        private String ccName;
        private String badge;
        private Map<String, Object> inputObj = new LinkedHashMap<String, Object>();

        public String getCcCode() {
            return ccCode;
        }

        public void setCcCode(String ccCode) {
            this.ccCode = ccCode;
        }

        public String getCcName() {
            return ccName;
        }

        public void setCcName(String ccName) {
            this.ccName = ccName;
        }

        public String getBadge() {
            return badge;
        }

        public void setBadge(String badge) {
            this.badge = badge;
        }

        public Map<String, Object> getInputObj() {
            return inputObj;
        }

        public void setInputObj(Map<String, Object> inputObj) {
            this.inputObj = inputObj == null ? new LinkedHashMap<String, Object>() : inputObj;
        }
    }

    public static class SelectCcRequestDto {
        private Integer selectedCcIndex;
        private List<CcPresetDto> ccPresetList = new ArrayList<CcPresetDto>();

        public Integer getSelectedCcIndex() {
            return selectedCcIndex;
        }

        public void setSelectedCcIndex(Integer selectedCcIndex) {
            this.selectedCcIndex = selectedCcIndex;
        }

        public List<CcPresetDto> getCcPresetList() {
            return ccPresetList;
        }

        public void setCcPresetList(List<CcPresetDto> ccPresetList) {
            this.ccPresetList = ccPresetList == null ? new ArrayList<CcPresetDto>() : ccPresetList;
        }
    }

    public static class SfRecalculateRequestDto {
        private Integer sourceCcIndex;
        private Map<String, Object> inputObj = new LinkedHashMap<String, Object>();
        private List<CcPresetDto> ccPresetList = new ArrayList<CcPresetDto>();

        public Integer getSourceCcIndex() {
            return sourceCcIndex;
        }

        public void setSourceCcIndex(Integer sourceCcIndex) {
            this.sourceCcIndex = sourceCcIndex;
        }

        public Map<String, Object> getInputObj() {
            return inputObj;
        }

        public void setInputObj(Map<String, Object> inputObj) {
            this.inputObj = inputObj == null ? new LinkedHashMap<String, Object>() : inputObj;
        }

        public List<CcPresetDto> getCcPresetList() {
            return ccPresetList;
        }

        public void setCcPresetList(List<CcPresetDto> ccPresetList) {
            this.ccPresetList = ccPresetList == null ? new ArrayList<CcPresetDto>() : ccPresetList;
        }
    }

    public static class SfRecalculateResponseDto {
        private String activeTab;
        private Integer selectedCcIndex;
        private List<PlanDto> sfd = new ArrayList<PlanDto>();
        private long savedTimestamp;

        public String getActiveTab() {
            return activeTab;
        }

        public void setActiveTab(String activeTab) {
            this.activeTab = activeTab;
        }

        public Integer getSelectedCcIndex() {
            return selectedCcIndex;
        }

        public void setSelectedCcIndex(Integer selectedCcIndex) {
            this.selectedCcIndex = selectedCcIndex;
        }

        public List<PlanDto> getSfd() {
            return sfd;
        }

        public void setSfd(List<PlanDto> sfd) {
            this.sfd = sfd == null ? new ArrayList<PlanDto>() : sfd;
        }

        public long getSavedTimestamp() {
            return savedTimestamp;
        }

        public void setSavedTimestamp(long savedTimestamp) {
            this.savedTimestamp = savedTimestamp;
        }
    }

    public static class BoardStateDto {
        private String activeTab;
        private Integer selectedCcIndex;
        private List<Integer> amountOptions = new ArrayList<Integer>();
        private List<PlanDto> ccd = new ArrayList<PlanDto>();
        private List<PlanDto> sfd = new ArrayList<PlanDto>();

        public String getActiveTab() {
            return activeTab;
        }

        public void setActiveTab(String activeTab) {
            this.activeTab = activeTab;
        }

        public Integer getSelectedCcIndex() {
            return selectedCcIndex;
        }

        public void setSelectedCcIndex(Integer selectedCcIndex) {
            this.selectedCcIndex = selectedCcIndex;
        }

        public List<Integer> getAmountOptions() {
            return amountOptions;
        }

        public void setAmountOptions(List<Integer> amountOptions) {
            this.amountOptions = amountOptions == null ? new ArrayList<Integer>() : amountOptions;
        }

        public List<PlanDto> getCcd() {
            return ccd;
        }

        public void setCcd(List<PlanDto> ccd) {
            this.ccd = ccd == null ? new ArrayList<PlanDto>() : ccd;
        }

        public List<PlanDto> getSfd() {
            return sfd;
        }

        public void setSfd(List<PlanDto> sfd) {
            this.sfd = sfd == null ? new ArrayList<PlanDto>() : sfd;
        }
    }

    public static class PlanDto {
        private String planType;
        private String planKey;
        private String planName;
        private Map<String, Object> premiumSummary = new LinkedHashMap<String, Object>();
        private Map<String, Object> inputObj = new LinkedHashMap<String, Object>();
        private List<TreatyDto> treatyList = new ArrayList<TreatyDto>();
        private Map<String, Object> tabCustomInfo = new LinkedHashMap<String, Object>();

        public String getPlanType() {
            return planType;
        }

        public void setPlanType(String planType) {
            this.planType = planType;
        }

        public String getPlanKey() {
            return planKey;
        }

        public void setPlanKey(String planKey) {
            this.planKey = planKey;
        }

        public String getPlanName() {
            return planName;
        }

        public void setPlanName(String planName) {
            this.planName = planName;
        }

        public Map<String, Object> getPremiumSummary() {
            return premiumSummary;
        }

        public void setPremiumSummary(Map<String, Object> premiumSummary) {
            this.premiumSummary = premiumSummary == null ? new LinkedHashMap<String, Object>() : premiumSummary;
        }

        public Map<String, Object> getInputObj() {
            return inputObj;
        }

        public void setInputObj(Map<String, Object> inputObj) {
            this.inputObj = inputObj == null ? new LinkedHashMap<String, Object>() : inputObj;
        }

        public List<TreatyDto> getTreatyList() {
            return treatyList;
        }

        public void setTreatyList(List<TreatyDto> treatyList) {
            this.treatyList = treatyList == null ? new ArrayList<TreatyDto>() : treatyList;
        }

        public Map<String, Object> getTabCustomInfo() {
            return tabCustomInfo;
        }

        public void setTabCustomInfo(Map<String, Object> tabCustomInfo) {
            this.tabCustomInfo = tabCustomInfo == null ? new LinkedHashMap<String, Object>() : tabCustomInfo;
        }
    }

    public static class TreatyDto {
        private String treatyCd;
        private String treatyName;
        private String groupName;
        private String displayName;
        private int joinAmount;
        private int defaultJoinAmount;
        private List<Integer> selectableJoinAmounts = new ArrayList<Integer>();
        private String parentTreatyCd;

        public String getTreatyCd() {
            return treatyCd;
        }

        public void setTreatyCd(String treatyCd) {
            this.treatyCd = treatyCd;
        }

        public String getTreatyName() {
            return treatyName;
        }

        public void setTreatyName(String treatyName) {
            this.treatyName = treatyName;
        }

        public String getGroupName() {
            return groupName;
        }

        public void setGroupName(String groupName) {
            this.groupName = groupName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public void setDisplayName(String displayName) {
            this.displayName = displayName;
        }

        public int getJoinAmount() {
            return joinAmount;
        }

        public void setJoinAmount(int joinAmount) {
            this.joinAmount = joinAmount;
        }

        public int getDefaultJoinAmount() {
            return defaultJoinAmount;
        }

        public void setDefaultJoinAmount(int defaultJoinAmount) {
            this.defaultJoinAmount = defaultJoinAmount;
        }

        public List<Integer> getSelectableJoinAmounts() {
            return selectableJoinAmounts;
        }

        public void setSelectableJoinAmounts(List<Integer> selectableJoinAmounts) {
            this.selectableJoinAmounts = selectableJoinAmounts == null ? new ArrayList<Integer>() : selectableJoinAmounts;
        }

        public String getParentTreatyCd() {
            return parentTreatyCd;
        }

        public void setParentTreatyCd(String parentTreatyCd) {
            this.parentTreatyCd = parentTreatyCd;
        }
    }

    public static class SnapshotRowDto {
        private Long id;
        private long timestamp;
        private String payloadJson;
        private LocalDateTime createdAt;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(long timestamp) {
            this.timestamp = timestamp;
        }

        public String getPayloadJson() {
            return payloadJson;
        }

        public void setPayloadJson(String payloadJson) {
            this.payloadJson = payloadJson;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }
    }
}
