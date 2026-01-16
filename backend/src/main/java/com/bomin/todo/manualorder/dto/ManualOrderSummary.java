package com.bomin.todo.manualorder.dto;

import java.math.BigDecimal;

public class ManualOrderSummary {
    private final BigDecimal budget;
    private final BigDecimal amountA;
    private final BigDecimal amountB;

    private ManualOrderSummary(Builder builder) {
        this.budget = builder.budget;
        this.amountA = builder.amountA;
        this.amountB = builder.amountB;
    }

    public static Builder builder() {
        return new Builder();
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public BigDecimal getAmountA() {
        return amountA;
    }

    public BigDecimal getAmountB() {
        return amountB;
    }

    public static class Builder {
        private BigDecimal budget;
        private BigDecimal amountA;
        private BigDecimal amountB;

        public Builder budget(BigDecimal budget) {
            this.budget = budget;
            return this;
        }

        public Builder amountA(BigDecimal amountA) {
            this.amountA = amountA;
            return this;
        }

        public Builder amountB(BigDecimal amountB) {
            this.amountB = amountB;
            return this;
        }

        public ManualOrderSummary build() {
            return new ManualOrderSummary(this);
        }
    }
}
