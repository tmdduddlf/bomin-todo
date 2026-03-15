package com.bomin.todo.premiumccsf.controller;

import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.BoardStateDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.BootRequestDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.SelectCcRequestDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.SelectCcResponseDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.SfRecalculateRequestDto;
import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.SfRecalculateResponseDto;
import com.bomin.todo.premiumccsf.service.PremiumCcsfService;
import jakarta.servlet.http.HttpSession;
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

    @PostMapping("/boot")
    public BoardStateDto boot(@RequestBody(required = false) BootRequestDto request, HttpSession session) {
        return premiumCcsfService.boot(request, session);
    }

    @PostMapping("/cc/select")
    public SelectCcResponseDto selectCc(@RequestBody(required = false) SelectCcRequestDto request, HttpSession session) {
        return premiumCcsfService.selectCc(request, session);
    }

    @PostMapping("/sf/recalculate")
    public SfRecalculateResponseDto recalculateSf(@RequestBody(required = false) SfRecalculateRequestDto request, HttpSession session) {
        return premiumCcsfService.recalculateSf(request, session);
    }
}
