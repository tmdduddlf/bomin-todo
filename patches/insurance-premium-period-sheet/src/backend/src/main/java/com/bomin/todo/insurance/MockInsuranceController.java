package com.bomin.todo.insurance;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mock")
public class MockInsuranceController {
    @GetMapping("/payment-periods")
    public List<Map<String, String>> getPaymentPeriods() {
        // [PATCH:insurance-premium-period-sheet] mock data for closed network demo
        return List.of(
                Map.of("label", "10년", "value", "10"),
                Map.of("label", "15년", "value", "15"),
                Map.of("label", "20년", "value", "20"),
                Map.of("label", "25년", "value", "25"),
                Map.of("label", "30년", "value", "30")
        );
    }
}
