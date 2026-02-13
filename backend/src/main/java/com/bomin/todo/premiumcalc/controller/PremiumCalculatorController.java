package com.bomin.todo.premiumcalc.controller;

import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.CalculateRequestDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.CalculateResponseDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.ConfigResponseDto;
import com.bomin.todo.premiumcalc.service.PremiumCalculatorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/premium-calculator")
public class PremiumCalculatorController {
    // 설명: 계산기 핵심 비즈니스 로직을 담당하는 서비스
    // 기능: 컨트롤러는 요청/응답 라우팅만 하고 계산은 서비스에 위임
    private final PremiumCalculatorService premiumCalculatorService;

    public PremiumCalculatorController(PremiumCalculatorService premiumCalculatorService) {
        this.premiumCalculatorService = premiumCalculatorService; // 생성자 주입: 서비스 의존성 연결
    }

    /**
     * 설명: 계산기 초기 설정 조회 API.
     * 기능: 화면에서 필요한 베이스 특약/선택지 데이터 반환.
     * 예시: GET /api/premium-calculator/config 호출 시 cd1~cd6 설정 응답.
     */
    @GetMapping("/config")
    public ConfigResponseDto loadConfig() {
        return premiumCalculatorService.loadConfig(); // 설정 조회를 서비스에 위임
    }

    /**
     * 설명: 보험료 계산 실행 API.
     * 기능: 특약별 가입금액 payload를 받아 규칙 적용 후 계산 결과 반환.
     * 예시: POST body에 [{cd:"cd1",joinAmount:1500}]를 보내면 결과 금액/경고를 응답.
     */
    @PostMapping("/calculate")
    public CalculateResponseDto calculate(@RequestBody(required = false) CalculateRequestDto request) {
        return premiumCalculatorService.calculate(request); // 계산 요청을 서비스에 위임
    }
}
