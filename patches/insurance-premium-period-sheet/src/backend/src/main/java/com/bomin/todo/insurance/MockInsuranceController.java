package com.bomin.todo.insurance;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mock")
public class MockInsuranceController {
    @GetMapping("/payment-periods")
    public List<Map<String, String>> getPaymentPeriods() {
        // [PATCH:insurance-premium-period-sheet] mock data for closed network demo
        List<Map<String, String>> rows = new ArrayList<>();
        rows.add(buildItem("10년", "10"));
        rows.add(buildItem("15년", "15"));
        rows.add(buildItem("20년", "20"));
        rows.add(buildItem("25년", "25"));
        rows.add(buildItem("30년", "30"));
        return rows;
    }

    private Map<String, String> buildItem(String label, String value) {
        Map<String, String> item = new HashMap<>();
        item.put("label", label);
        item.put("value", value);
        return item;
    }
}
