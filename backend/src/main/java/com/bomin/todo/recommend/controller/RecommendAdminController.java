package com.bomin.todo.recommend.controller;

import com.bomin.todo.recommend.dto.RecommendDto.AdminSearch;
import com.bomin.todo.recommend.dto.RecommendDto.CaseCount;
import com.bomin.todo.recommend.dto.RecommendDto.PlanResponse;
import com.bomin.todo.recommend.dto.RecommendDto.SearchRequest;
import com.bomin.todo.recommend.dto.RecommendDto.UploadResult;
import com.bomin.todo.recommend.dto.RecommendDto.ValidationResult;
import com.bomin.todo.recommend.model.RecommendPlan;
import com.bomin.todo.recommend.service.RecommendAdminService;
import com.bomin.todo.recommend.service.RecommendService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/recommend/admin")
public class RecommendAdminController {
    private final RecommendAdminService adminService;
    private final RecommendService recommendService;

    public RecommendAdminController(RecommendAdminService adminService,
                                    RecommendService recommendService) {
        this.adminService = adminService;
        this.recommendService = recommendService;
    }

    @PostMapping("/upload")
    public UploadResult upload(@RequestParam("file") MultipartFile file) {
        return adminService.upload(file);
    }

    @GetMapping("/plans")
    public List<RecommendPlan> listPlan(@ModelAttribute AdminSearch search) {
        return adminService.listPlan(search);
    }

    @GetMapping("/plans/{id}")
    public RecommendPlan getPlan(@PathVariable("id") long id) {
        return adminService.getPlan(id);
    }

    @PostMapping("/plans")
    public RecommendPlan savePlan(@RequestBody RecommendPlan plan) {
        return adminService.savePlan(plan);
    }

    @PutMapping("/plans/{id}")
    public RecommendPlan updatePlan(@PathVariable("id") long id, @RequestBody RecommendPlan plan) {
        return adminService.updatePlan(id, plan);
    }

    @DeleteMapping("/plans/{id}")
    public ResponseEntity<Void> deletePlan(@PathVariable("id") long id) {
        adminService.deletePlan(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/conditions/count")
    public CaseCount countCase() {
        return adminService.countCase();
    }

    @PostMapping("/conditions/search")
    public PlanResponse getCase(@RequestBody SearchRequest request) {
        return recommendService.getPlan(request);
    }

    @PostMapping("/validate")
    public ValidationResult validateData() {
        return adminService.validateData();
    }
}
