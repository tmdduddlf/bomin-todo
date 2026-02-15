package com.bomin.todo.premiumcalc.controller;

import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.CalculateRequestDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.ConfigResponseDto;
import com.bomin.todo.premiumcalc.dto.PremiumCalculatorDto.RecommendationResponseDto;
import com.bomin.todo.premiumcalc.service.PremiumCalculatorService;
import com.bomin.todo.service.PasswordAuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/premium-calculator")
public class PremiumCalculatorController {
    // 설명: 계산기 핵심 비즈니스 로직을 담당하는 서비스
    // 기능: 컨트롤러는 요청/응답 라우팅만 하고 계산은 서비스에 위임
    private final PremiumCalculatorService premiumCalculatorService;
    private final PasswordAuthService passwordAuthService;

    public PremiumCalculatorController(PremiumCalculatorService premiumCalculatorService,
                                       PasswordAuthService passwordAuthService) {
        this.premiumCalculatorService = premiumCalculatorService; // 생성자 주입: 서비스 의존성 연결
        this.passwordAuthService = passwordAuthService;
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
     * 기능: calculationMode(TEMPLATE/SINGLE/COMPOUND)에 따라 계산 경로를 분기한다.
     */
    @PostMapping("/calculate")
    public RecommendationResponseDto calculate(@RequestBody(required = false) CalculateRequestDto request,
                                               HttpSession session) {
        Long userId = passwordAuthService.getSessionUserId(session);
        return premiumCalculatorService.calculate(request, session, userId); // 계산 요청을 서비스에 위임
    }

    /**
     * 설명: timestamp로 저장된 입력 스냅샷을 불러와 추천설계를 복원 계산한다.
     * 기능: designInputKey는 스냅샷 내부값을 사용하므로 쿼리로 받지 않는다.
     */
    @GetMapping("/calculate/by-input")
    public RecommendationResponseDto calculateByInput(@RequestParam("timestamp") long timestamp,
                                                      HttpSession session) {
        Long userId = passwordAuthService.getSessionUserId(session);
        return premiumCalculatorService.calculateByInputSnapshot(timestamp, session, userId);
    }
}
