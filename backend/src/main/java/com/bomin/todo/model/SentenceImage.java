package com.bomin.todo.model;

import java.time.LocalDateTime;

public class SentenceImage {
    private Long sentenceId;
    private Integer panelIndex;
    private String imageUrl;
    private String altText;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getSentenceId() {
        return sentenceId;
    }

    public void setSentenceId(Long sentenceId) {
        this.sentenceId = sentenceId;
    }

    public Integer getPanelIndex() {
        return panelIndex;
    }

    public void setPanelIndex(Integer panelIndex) {
        this.panelIndex = panelIndex;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getAltText() {
        return altText;
    }

    public void setAltText(String altText) {
        this.altText = altText;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
