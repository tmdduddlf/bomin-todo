package com.bomin.todo.manualorder;

import com.bomin.todo.manualorder.dto.ManualOrderRequest;
import com.bomin.todo.manualorder.dto.ManualOrderResponse;
import com.bomin.todo.manualorder.dto.ValidationIssue;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ManualOrderServiceTest {
    @Test
    void calculatesOrdersWithDefaultRules() {
        ManualOrderRequest request = ManualOrderRequest.builder()
                .symbol("TQQQ")
                .avgPrice(new BigDecimal("100"))
                .basePrice(new BigDecimal("90"))
                .basePriceType(BasePriceType.CURRENT)
                .totalAmount(new BigDecimal("1000"))
                .ratioA(new BigDecimal("0.5"))
                .ratioB(new BigDecimal("0.5"))
                .downsidePct(BigDecimal.ZERO)
                .addPct(new BigDecimal("0.1"))
                .profitPct(new BigDecimal("0.1"))
                .orderType(OrderType.LIMIT)
                .validity(Validity.DAY)
                .rounding(RoundingRule.FLOOR)
                .sellQtyMode(SellQtyMode.CALCULATED)
                .build();

        ManualOrderService service = new ManualOrderService();
        ManualOrderResponse response = service.preview(request);

        assertTrue(response.getErrors().isEmpty());
        assertEquals(3, response.getOrders().size());
        assertEquals("평단이하 매수", response.getOrders().get(0).getName());
        assertEquals(new BigDecimal("100.00"), response.getOrders().get(0).getPrice());
        assertEquals(new BigDecimal("5"), response.getOrders().get(0).getQty());
        assertEquals("체결 유도용 매수", response.getOrders().get(1).getName());
        assertEquals(new BigDecimal("99.00"), response.getOrders().get(1).getPrice());
        assertEquals(new BigDecimal("5"), response.getOrders().get(1).getQty());
        assertEquals("익절 매도", response.getOrders().get(2).getName());
        assertEquals(new BigDecimal("110.00"), response.getOrders().get(2).getPrice());
        assertEquals(new BigDecimal("10"), response.getOrders().get(2).getQty());
    }

    @Test
    void failsWhenRatioSumIsInvalid() {
        ManualOrderRequest request = ManualOrderRequest.builder()
                .symbol("SOXL")
                .avgPrice(new BigDecimal("25"))
                .basePrice(new BigDecimal("25"))
                .basePriceType(BasePriceType.CURRENT)
                .totalAmount(new BigDecimal("100"))
                .ratioA(new BigDecimal("0.7"))
                .ratioB(new BigDecimal("0.4"))
                .downsidePct(BigDecimal.ZERO)
                .addPct(new BigDecimal("0.1"))
                .profitPct(new BigDecimal("0.1"))
                .orderType(OrderType.LIMIT)
                .validity(Validity.DAY)
                .rounding(RoundingRule.FLOOR)
                .sellQtyMode(SellQtyMode.CALCULATED)
                .build();

        ManualOrderService service = new ManualOrderService();
        ManualOrderResponse response = service.preview(request);

        boolean hasRatioSum = false;
        for (ValidationIssue issue : response.getErrors()) {
            if ("ratio_sum".equals(issue.getCode())) {
                hasRatioSum = true;
                break;
            }
        }
        assertTrue(hasRatioSum);
    }
}
