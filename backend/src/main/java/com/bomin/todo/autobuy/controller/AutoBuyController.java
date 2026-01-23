package com.bomin.todo.autobuy.controller;

import com.bomin.todo.autobuy.dto.PerformanceResponse;
import com.bomin.todo.autobuy.dto.StrategyRunRequest;
import com.bomin.todo.autobuy.dto.StrategyRunResponse;
import com.bomin.todo.autobuy.dto.StrategyStartRequest;
import com.bomin.todo.autobuy.dto.StrategyStatusResponse;
import com.bomin.todo.autobuy.model.OrderFill;
import com.bomin.todo.autobuy.model.Position;
import com.bomin.todo.autobuy.model.StrategyConfig;
import com.bomin.todo.autobuy.model.TradeLog;
import com.bomin.todo.autobuy.model.TradeOrder;
import com.bomin.todo.autobuy.service.StrategyService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class AutoBuyController {
    private final StrategyService strategyService;

    public AutoBuyController(StrategyService strategyService) {
        this.strategyService = strategyService;
    }

    @PostMapping("/strategy/start")
    public StrategyStatusResponse start(@Valid @RequestBody StrategyStartRequest request) {
        StrategyConfig config = strategyService.start(request);
        return toStatus(config);
    }

    @PostMapping("/strategy/stop")
    public StrategyStatusResponse stop() {
        StrategyConfig config = strategyService.stopLatest();
        return config == null ? null : toStatus(config);
    }

    @GetMapping("/strategy/status")
    public StrategyStatusResponse status() {
        StrategyConfig config = strategyService.getLatest();
        return config == null ? null : toStatus(config);
    }

    @PostMapping("/strategy/run-daily")
    public StrategyRunResponse runDaily(@Valid @RequestBody StrategyRunRequest request) {
        return strategyService.runDaily(request);
    }

    @GetMapping("/orders")
    public List<TradeOrder> orders(@RequestParam(value = "strategyId", required = false) Long strategyId) {
        return strategyService.getOrders(strategyId);
    }

    @GetMapping("/fills")
    public List<OrderFill> fills() {
        return strategyService.getFills();
    }

    @GetMapping("/positions")
    public Position position(@RequestParam(value = "strategyId", required = false) Long strategyId) {
        return strategyService.getPosition(strategyId);
    }

    @GetMapping("/performance")
    public PerformanceResponse performance(@RequestParam(value = "strategyId", required = false) Long strategyId) {
        return strategyService.getPerformance(strategyId);
    }

    @GetMapping("/logs")
    public List<TradeLog> logs() {
        return strategyService.getLogs();
    }

    private StrategyStatusResponse toStatus(StrategyConfig config) {
        StrategyStatusResponse response = new StrategyStatusResponse();
        response.setId(config.getId());
        response.setSymbol(config.getSymbol());
        response.setSplitCount(config.getSplitCount());
        response.setUsedParts(config.getUsedParts());
        response.setDailyAmount(config.getDailyAmount());
        response.setTargetProfitPct(config.getTargetProfitPct());
        response.setStatus(config.getStatus());
        response.setCreatedAt(config.getCreatedAt());
        return response;
    }
}
