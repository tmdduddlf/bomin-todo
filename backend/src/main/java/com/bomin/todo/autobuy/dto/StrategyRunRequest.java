package com.bomin.todo.autobuy.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class StrategyRunRequest {
    @NotNull
    @Positive
    private BigDecimal price;

    @Positive
    private BigDecimal locPrice;

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getLocPrice() {
        return locPrice;
    }

    public void setLocPrice(BigDecimal locPrice) {
        this.locPrice = locPrice;
    }
}
