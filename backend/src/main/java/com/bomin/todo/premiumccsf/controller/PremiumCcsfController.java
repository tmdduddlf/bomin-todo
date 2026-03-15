package com.bomin.todo.premiumccsf.controller;

import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.CalculateRequestDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.CalculateResponseDto;
import com.bomin.todo.premiumccsf.service.PremiumCcsfService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/premium-ccsf")
public class PremiumCcsfController {
    private final PremiumCcsfService premiumCcsfService;

    public PremiumCcsfController(PremiumCcsfService premiumCcsfService) {
        this.premiumCcsfService = premiumCcsfService;
    }

    @PostMapping("/calculate")
    public CalculateResponseDto calculate(@RequestBody(required = false) CalculateRequestDto request) {
        return premiumCcsfService.calculate(request);
    }
}
