package com.bomin.todo.manualorder;

import com.bomin.todo.manualorder.dto.ManualOrderResponse;
import com.bomin.todo.manualorder.dto.ManualOrderRequest;
import com.bomin.todo.manualorder.dto.ValidationIssue;

import java.util.Collections;
import java.util.List;

public class ManualOrderService {
    private final ManualOrderValidator validator = new ManualOrderValidator();
    private final ManualOrderCalculator calculator = new ManualOrderCalculator();
    private final ManualOrderOrderFactory orderFactory = new ManualOrderOrderFactory();

    public ManualOrderResponse preview(ManualOrderRequest request) {
        List<ValidationIssue> errors = validator.validate(request);
        if (!errors.isEmpty()) {
            return ManualOrderResponse.builder()
                    .errors(errors)
                    .warnings(Collections.emptyList())
                    .build();
        }

        ManualOrderCalculation calculation = calculator.calculate(request);
        ManualOrderContext context = new ManualOrderContext(
                request.getOrderType(),
                request.getValidity()
        );

        return ManualOrderResponse.builder()
                .summary(orderFactory.buildSummary(calculation))
                .orders(orderFactory.buildOrders(calculation, context))
                .warnings(orderFactory.buildWarnings(calculation))
                .errors(Collections.emptyList())
                .build();
    }
}
