package com.bomin.todo.premiumcalc.model;

import java.time.LocalDateTime;

public class PremiumCalcInputSnapshot {
    private Long id;
    private Long userId;
    private String designInputKey;
    private long inputTimestamp;
    private int recommendationIndex;
    private String payloadJson;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getDesignInputKey() {
        return designInputKey;
    }

    public void setDesignInputKey(String designInputKey) {
        this.designInputKey = designInputKey;
    }

    public long getInputTimestamp() {
        return inputTimestamp;
    }

    public void setInputTimestamp(long inputTimestamp) {
        this.inputTimestamp = inputTimestamp;
    }

    public int getRecommendationIndex() {
        return recommendationIndex;
    }

    public void setRecommendationIndex(int recommendationIndex) {
        this.recommendationIndex = recommendationIndex;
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
