package com.bomin.todo.controller;

import com.bomin.todo.dto.PasswordAuthResponse;
import com.bomin.todo.dto.PasswordLoginRequest;
import com.bomin.todo.service.PasswordAuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/password-auth")
public class PasswordAuthController {
    private final PasswordAuthService authService;

    public PasswordAuthController(PasswordAuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<PasswordAuthResponse> login(
            @Valid @RequestBody PasswordLoginRequest request,
            HttpSession session
    ) {
        try {
            return ResponseEntity.ok(authService.loginOrRegister(request, session));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(401).body(new PasswordAuthResponse(false, null));
        }
    }

    @GetMapping("/me")
    public PasswordAuthResponse me(HttpSession session) {
        return authService.getSessionUser(session);
    }

    @PostMapping("/logout")
    public PasswordAuthResponse logout(HttpSession session) {
        return authService.logout(session);
    }
}
