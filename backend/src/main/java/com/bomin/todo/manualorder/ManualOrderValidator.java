package com.bomin.todo.manualorder;

import com.bomin.todo.manualorder.dto.ManualOrderRequest;
import com.bomin.todo.manualorder.dto.ValidationIssue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

class ManualOrderValidator {
    private static final BigDecimal RATIO_TOLERANCE = new BigDecimal("0.001");

    List<ValidationIssue> validate(ManualOrderRequest request) {
        List<ValidationIssue> issues = new ArrayList<>();

        if (request == null) {
            issues.add(issue("request", "요청값이 비어 있습니다."));
            return issues;
        }

        if (isBlank(request.getSymbol())) {
            issues.add(issue("symbol", "종목을 입력하세요."));
        }

        if (!isPositive(request.getAvgPrice())) {
            issues.add(issue("avg_price", "평단은 0보다 커야 합니다."));
        }

        if (!isPositive(request.getBasePrice())) {
            issues.add(issue("base_price", "기준가는 0보다 커야 합니다."));
        }

        if (!isNonNegative(request.getDownsidePct())) {
            issues.add(issue("downside", "하방%는 0 이상이어야 합니다."));
        }

        if (!isNonNegative(request.getAddPct())) {
            issues.add(issue("add_pct", "상단 가산율은 0 이상이어야 합니다."));
        }

        if (!isNonNegative(request.getProfitPct())) {
            issues.add(issue("profit_pct", "익절률은 0 이상이어야 합니다."));
        }

        if (request.getOrderType() == null) {
            issues.add(issue("order_type", "주문유형을 선택하세요."));
        }

        if (request.getValidity() == null) {
            issues.add(issue("validity", "유효기간을 선택하세요."));
        }

        if (request.getRounding() == null) {
            issues.add(issue("rounding", "수량 라운딩 규칙을 선택하세요."));
        }

        if (request.getSellQtyMode() == null) {
            issues.add(issue("sell_qty_mode", "익절 매도 수량 기준을 선택하세요."));
        }

        if (!isPositive(request.getRatioA()) || !isPositive(request.getRatioB())) {
            issues.add(issue("ratio", "매수 분할비율은 0보다 커야 합니다."));
        } else {
            BigDecimal ratioSum = request.getRatioA().add(request.getRatioB());
            if (ratioSum.subtract(BigDecimal.ONE).abs().compareTo(RATIO_TOLERANCE) > 0) {
                issues.add(issue("ratio_sum", "매수 분할비율 합계가 1이 되어야 합니다."));
            }
        }

        if (!hasBudget(request)) {
            issues.add(issue("budget", "총투입금 또는 1회차 매수금/분할횟수를 입력하세요."));
        }

        if (request.getSellQtyMode() == SellQtyMode.HOLDING && !isPositive(request.getHoldingQty())) {
            issues.add(issue("holding_qty", "보유수량을 입력하세요."));
        }

        return issues;
    }

    private boolean hasBudget(ManualOrderRequest request) {
        if (isPositive(request.getTotalAmount())) {
            return true;
        }
        return isPositive(request.getPerBuyAmount()) && request.getSplitCount() != null
                && request.getSplitCount() > 0;
    }

    private boolean isPositive(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }

    private boolean isNonNegative(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) >= 0;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private ValidationIssue issue(String code, String message) {
        return ValidationIssue.builder().code(code).message(message).build();
    }
}
