package com.bomin.todo.manualorder.dto;

import com.bomin.todo.manualorder.BasePriceType;
import com.bomin.todo.manualorder.OrderType;
import com.bomin.todo.manualorder.RoundingRule;
import com.bomin.todo.manualorder.SellQtyMode;
import com.bomin.todo.manualorder.Validity;

import java.math.BigDecimal;

public class ManualOrderRequest {
    private final String symbol;
    private final BigDecimal avgPrice;
    private final BigDecimal basePrice;
    private final BasePriceType basePriceType;
    private final BigDecimal totalAmount;
    private final BigDecimal perBuyAmount;
    private final Integer splitCount;
    private final BigDecimal ratioA;
    private final BigDecimal ratioB;
    private final BigDecimal downsidePct;
    private final BigDecimal addPct;
    private final BigDecimal profitPct;
    private final OrderType orderType;
    private final Validity validity;
    private final RoundingRule rounding;
    private final SellQtyMode sellQtyMode;
    private final BigDecimal holdingQty;

    private ManualOrderRequest(Builder builder) {
        this.symbol = builder.symbol;
        this.avgPrice = builder.avgPrice;
        this.basePrice = builder.basePrice;
        this.basePriceType = builder.basePriceType;
        this.totalAmount = builder.totalAmount;
        this.perBuyAmount = builder.perBuyAmount;
        this.splitCount = builder.splitCount;
        this.ratioA = builder.ratioA;
        this.ratioB = builder.ratioB;
        this.downsidePct = builder.downsidePct;
        this.addPct = builder.addPct;
        this.profitPct = builder.profitPct;
        this.orderType = builder.orderType;
        this.validity = builder.validity;
        this.rounding = builder.rounding;
        this.sellQtyMode = builder.sellQtyMode;
        this.holdingQty = builder.holdingQty;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getSymbol() {
        return symbol;
    }

    public BigDecimal getAvgPrice() {
        return avgPrice;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public BasePriceType getBasePriceType() {
        return basePriceType;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BigDecimal getPerBuyAmount() {
        return perBuyAmount;
    }

    public Integer getSplitCount() {
        return splitCount;
    }

    public BigDecimal getRatioA() {
        return ratioA;
    }

    public BigDecimal getRatioB() {
        return ratioB;
    }

    public BigDecimal getDownsidePct() {
        return downsidePct;
    }

    public BigDecimal getAddPct() {
        return addPct;
    }

    public BigDecimal getProfitPct() {
        return profitPct;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public Validity getValidity() {
        return validity;
    }

    public RoundingRule getRounding() {
        return rounding;
    }

    public SellQtyMode getSellQtyMode() {
        return sellQtyMode;
    }

    public BigDecimal getHoldingQty() {
        return holdingQty;
    }

    public static class Builder {
        private String symbol;
        private BigDecimal avgPrice;
        private BigDecimal basePrice;
        private BasePriceType basePriceType;
        private BigDecimal totalAmount;
        private BigDecimal perBuyAmount;
        private Integer splitCount;
        private BigDecimal ratioA;
        private BigDecimal ratioB;
        private BigDecimal downsidePct;
        private BigDecimal addPct;
        private BigDecimal profitPct;
        private OrderType orderType;
        private Validity validity;
        private RoundingRule rounding;
        private SellQtyMode sellQtyMode;
        private BigDecimal holdingQty;

        public Builder symbol(String symbol) {
            this.symbol = symbol;
            return this;
        }

        public Builder avgPrice(BigDecimal avgPrice) {
            this.avgPrice = avgPrice;
            return this;
        }

        public Builder basePrice(BigDecimal basePrice) {
            this.basePrice = basePrice;
            return this;
        }

        public Builder basePriceType(BasePriceType basePriceType) {
            this.basePriceType = basePriceType;
            return this;
        }

        public Builder totalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
            return this;
        }

        public Builder perBuyAmount(BigDecimal perBuyAmount) {
            this.perBuyAmount = perBuyAmount;
            return this;
        }

        public Builder splitCount(Integer splitCount) {
            this.splitCount = splitCount;
            return this;
        }

        public Builder ratioA(BigDecimal ratioA) {
            this.ratioA = ratioA;
            return this;
        }

        public Builder ratioB(BigDecimal ratioB) {
            this.ratioB = ratioB;
            return this;
        }

        public Builder downsidePct(BigDecimal downsidePct) {
            this.downsidePct = downsidePct;
            return this;
        }

        public Builder addPct(BigDecimal addPct) {
            this.addPct = addPct;
            return this;
        }

        public Builder profitPct(BigDecimal profitPct) {
            this.profitPct = profitPct;
            return this;
        }

        public Builder orderType(OrderType orderType) {
            this.orderType = orderType;
            return this;
        }

        public Builder validity(Validity validity) {
            this.validity = validity;
            return this;
        }

        public Builder rounding(RoundingRule rounding) {
            this.rounding = rounding;
            return this;
        }

        public Builder sellQtyMode(SellQtyMode sellQtyMode) {
            this.sellQtyMode = sellQtyMode;
            return this;
        }

        public Builder holdingQty(BigDecimal holdingQty) {
            this.holdingQty = holdingQty;
            return this;
        }

        public ManualOrderRequest build() {
            return new ManualOrderRequest(this);
        }
    }
}
