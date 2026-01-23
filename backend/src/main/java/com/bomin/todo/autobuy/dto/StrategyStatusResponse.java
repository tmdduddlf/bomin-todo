package com.bomin.todo.autobuy.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StrategyStatusResponse {
    private Long id;
    private String symbol;
    private int splitCount;
    private int usedParts;
    private BigDecimal dailyAmount;
    private BigDecimal targetProfitPct;
    private String status;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public int getSplitCount() {
        return splitCount;
    }

    public void setSplitCount(int splitCount) {
        this.splitCount = splitCount;
    }

    public int getUsedParts() {
        return usedParts;
    }

    public void setUsedParts(int usedParts) {
        this.usedParts = usedParts;
    }

    public BigDecimal getDailyAmount() {
        return dailyAmount;
    }

    public void setDailyAmount(BigDecimal dailyAmount) {
        this.dailyAmount = dailyAmount;
    }

    public BigDecimal getTargetProfitPct() {
        return targetProfitPct;
    }

    public void setTargetProfitPct(BigDecimal targetProfitPct) {
        this.targetProfitPct = targetProfitPct;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
