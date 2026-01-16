package com.bomin.todo.manualorder;

import com.bomin.todo.manualorder.dto.ManualOrderItem;
import com.bomin.todo.manualorder.dto.ManualOrderSummary;
import com.bomin.todo.manualorder.dto.ValidationIssue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

class ManualOrderOrderFactory {
    ManualOrderSummary buildSummary(ManualOrderCalculation calculation) {
        return ManualOrderSummary.builder()
                .budget(calculation.getBudget())
                .amountA(calculation.getAmountA())
                .amountB(calculation.getAmountB())
                .build();
    }

    List<ManualOrderItem> buildOrders(ManualOrderCalculation calculation, ManualOrderContext context) {
        List<ManualOrderItem> orders = new ArrayList<>();

        orders.add(ManualOrderItem.builder()
                .id("buy-below")
                .name("평단이하 매수")
                .price(calculation.getPriceA())
                .qty(calculation.getQtyA())
                .amount(calculation.getAmountA())
                .orderType(context.getOrderType())
                .validity(context.getValidity())
                .build());

        orders.add(ManualOrderItem.builder()
                .id("buy-chase")
                .name("체결 유도용 매수")
                .price(calculation.getPriceB())
                .qty(calculation.getQtyB())
                .amount(calculation.getAmountB())
                .orderType(context.getOrderType())
                .validity(context.getValidity())
                .build());

        orders.add(ManualOrderItem.builder()
                .id("take-profit")
                .name("익절 매도")
                .price(calculation.getPriceSell())
                .qty(calculation.getSellQty())
                .amount(scaleMoney(calculation.getPriceSell().multiply(calculation.getSellQty())))
                .orderType(context.getOrderType())
                .validity(context.getValidity())
                .build());

        return orders;
    }

    List<ValidationIssue> buildWarnings(ManualOrderCalculation calculation) {
        List<ValidationIssue> warnings = new ArrayList<>();
        if (isZero(calculation.getQtyA())) {
            warnings.add(warn("qty_zero", "평단이하 매수 수량이 0이 됩니다."));
        }
        if (isZero(calculation.getQtyB())) {
            warnings.add(warn("qty_zero", "체결 유도용 매수 수량이 0이 됩니다."));
        }
        if (isZero(calculation.getSellQty())) {
            warnings.add(warn("sell_qty", "익절 매도 수량이 0이 됩니다."));
        }
        return warnings;
    }

    private boolean isZero(BigDecimal value) {
        return value == null || value.compareTo(BigDecimal.ZERO) == 0;
    }

    private ValidationIssue warn(String code, String message) {
        return ValidationIssue.builder().code(code).message(message).build();
    }

    private BigDecimal scaleMoney(BigDecimal value) {
        return value.setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
