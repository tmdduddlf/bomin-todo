package com.bomin.todo.manualorder;

import java.math.BigDecimal;

class ManualOrderCalculation {
    private final BigDecimal budget;
    private final BigDecimal amountA;
    private final BigDecimal amountB;
    private final BigDecimal priceA;
    private final BigDecimal priceB;
    private final BigDecimal priceSell;
    private final BigDecimal qtyA;
    private final BigDecimal qtyB;
    private final BigDecimal sellQty;

    ManualOrderCalculation(
            BigDecimal budget,
            BigDecimal amountA,
            BigDecimal amountB,
            BigDecimal priceA,
            BigDecimal priceB,
            BigDecimal priceSell,
            BigDecimal qtyA,
            BigDecimal qtyB,
            BigDecimal sellQty
    ) {
        this.budget = budget;
        this.amountA = amountA;
        this.amountB = amountB;
        this.priceA = priceA;
        this.priceB = priceB;
        this.priceSell = priceSell;
        this.qtyA = qtyA;
        this.qtyB = qtyB;
        this.sellQty = sellQty;
    }

    BigDecimal getBudget() {
        return budget;
    }

    BigDecimal getAmountA() {
        return amountA;
    }

    BigDecimal getAmountB() {
        return amountB;
    }

    BigDecimal getPriceA() {
        return priceA;
    }

    BigDecimal getPriceB() {
        return priceB;
    }

    BigDecimal getPriceSell() {
        return priceSell;
    }

    BigDecimal getQtyA() {
        return qtyA;
    }

    BigDecimal getQtyB() {
        return qtyB;
    }

    BigDecimal getSellQty() {
        return sellQty;
    }
}
