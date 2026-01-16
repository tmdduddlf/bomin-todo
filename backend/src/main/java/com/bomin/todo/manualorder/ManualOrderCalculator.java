package com.bomin.todo.manualorder;

import com.bomin.todo.manualorder.dto.ManualOrderRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;

class ManualOrderCalculator {
    ManualOrderCalculation calculate(ManualOrderRequest request) {
        BigDecimal budget = resolveBudget(request);
        BigDecimal amountA = scaleMoney(budget.multiply(request.getRatioA()));
        BigDecimal amountB = scaleMoney(budget.multiply(request.getRatioB()));

        BigDecimal priceA = scaleMoney(request.getAvgPrice()
                .multiply(BigDecimal.ONE.subtract(request.getDownsidePct())));
        BigDecimal priceB = scaleMoney(request.getBasePrice()
                .multiply(BigDecimal.ONE.add(request.getAddPct())));
        BigDecimal priceSell = scaleMoney(request.getAvgPrice()
                .multiply(BigDecimal.ONE.add(request.getProfitPct())));

        BigDecimal qtyA = roundQty(amountA.divide(priceA, 8, RoundingMode.HALF_UP), request.getRounding());
        BigDecimal qtyB = roundQty(amountB.divide(priceB, 8, RoundingMode.HALF_UP), request.getRounding());
        BigDecimal sellQty = resolveSellQty(qtyA, qtyB, request);

        return new ManualOrderCalculation(
                scaleMoney(budget),
                amountA,
                amountB,
                priceA,
                priceB,
                priceSell,
                qtyA,
                qtyB,
                sellQty
        );
    }

    private BigDecimal resolveBudget(ManualOrderRequest request) {
        if (request.getTotalAmount() != null && request.getTotalAmount().compareTo(BigDecimal.ZERO) > 0) {
            return request.getTotalAmount();
        }
        BigDecimal perBuy = request.getPerBuyAmount();
        int splitCount = request.getSplitCount() == null ? 0 : request.getSplitCount();
        return perBuy.multiply(new BigDecimal(splitCount));
    }

    private BigDecimal resolveSellQty(BigDecimal qtyA, BigDecimal qtyB, ManualOrderRequest request) {
        if (request.getSellQtyMode() == SellQtyMode.HOLDING) {
            return roundQty(request.getHoldingQty(), request.getRounding());
        }
        return roundQty(qtyA.add(qtyB), request.getRounding());
    }

    private BigDecimal roundQty(BigDecimal value, RoundingRule rule) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (rule == RoundingRule.FLOOR) {
            return value.setScale(0, RoundingMode.FLOOR);
        }
        return value.setScale(4, RoundingMode.HALF_UP);
    }

    private BigDecimal scaleMoney(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
