package com.bomin.todo.recommend.controller;

import com.bomin.todo.recommend.dto.RecommendDto.PlanResponse;
import com.bomin.todo.recommend.dto.RecommendDto.SearchRequest;
import com.bomin.todo.recommend.service.RecommendService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {
    private final RecommendService service;

    public RecommendController(RecommendService service) {
        this.service = service;
    }

    @PostMapping("/plans/search")
    public PlanResponse getPlan(@RequestBody SearchRequest request) {
        return service.getPlan(request);
    }
}
