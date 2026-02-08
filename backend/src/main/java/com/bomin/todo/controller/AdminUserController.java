package com.bomin.todo.controller;

import com.bomin.todo.dto.AdminUserCreateRequest;
import com.bomin.todo.dto.AdminUserResponse;
import com.bomin.todo.dto.AdminUserUpdateRequest;
import com.bomin.todo.model.PasswordUser;
import com.bomin.todo.service.AdminUserService;
import com.bomin.todo.service.PasswordAuthService;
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

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {
    private final PasswordAuthService authService;
    private final AdminUserService adminUserService;

    public AdminUserController(PasswordAuthService authService, AdminUserService adminUserService) {
        this.authService = authService;
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public ResponseEntity<List<AdminUserResponse>> list(HttpSession session) {
        PasswordUser admin = authService.requireAdmin(session);
        if (admin == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(adminUserService.list());
    }

    @PostMapping
    public ResponseEntity<AdminUserResponse> create(
            @Valid @RequestBody AdminUserCreateRequest request,
            HttpSession session
    ) {
        PasswordUser admin = authService.requireAdmin(session);
        if (admin == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(adminUserService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AdminUserResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody AdminUserUpdateRequest request,
            HttpSession session
    ) {
        PasswordUser admin = authService.requireAdmin(session);
        if (admin == null) {
            return ResponseEntity.status(401).build();
        }
        AdminUserResponse updated = adminUserService.update(id, request);
        if (updated == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpSession session) {
        PasswordUser admin = authService.requireAdmin(session);
        if (admin == null) {
            return ResponseEntity.status(401).build();
        }
        boolean deleted = adminUserService.delete(id);
        if (!deleted) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.noContent().build();
    }
}
