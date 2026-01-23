package com.bomin.todo.autobuy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class StrategyStartRequest {
    @NotBlank
    private String symbol;

    @NotNull
    @Positive
    private Integer splitCount;

    @NotNull
    @Positive
    private BigDecimal dailyAmount;

    @NotNull
    @Positive
    private BigDecimal targetProfitPct;

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public Integer getSplitCount() {
        return splitCount;
    }

    public void setSplitCount(Integer splitCount) {
        this.splitCount = splitCount;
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
}
