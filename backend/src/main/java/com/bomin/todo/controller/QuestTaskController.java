package com.bomin.todo.controller;

import com.bomin.todo.dto.QuestListResponse;
import com.bomin.todo.dto.QuestTaskCreateRequest;
import com.bomin.todo.dto.QuestTaskUpdateRequest;
import com.bomin.todo.model.QuestTask;
import com.bomin.todo.service.PasswordAuthService;
import com.bomin.todo.service.QuestTaskService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quests")
public class QuestTaskController {
    private final PasswordAuthService authService;
    private final QuestTaskService questTaskService;

    public QuestTaskController(PasswordAuthService authService, QuestTaskService questTaskService) {
        this.authService = authService;
        this.questTaskService = questTaskService;
    }

    @GetMapping
    public ResponseEntity<QuestListResponse> list(HttpSession session) {
        Long userId = authService.getSessionUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(questTaskService.list(userId));
    }

    @PostMapping
    public ResponseEntity<QuestTask> create(
            @Valid @RequestBody QuestTaskCreateRequest request,
            HttpSession session
    ) {
        Long userId = authService.getSessionUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        QuestTask created = questTaskService.create(userId, request);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<QuestTask> update(
            @PathVariable Long id,
            @Valid @RequestBody QuestTaskUpdateRequest request,
            HttpSession session
    ) {
        Long userId = authService.getSessionUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        QuestTask updated = questTaskService.update(userId, id, request);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpSession session) {
        Long userId = authService.getSessionUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        boolean deleted = questTaskService.delete(userId, id);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
