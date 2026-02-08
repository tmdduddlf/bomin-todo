package com.bomin.todo.service;

import com.bomin.todo.dto.AdminUserCreateRequest;
import com.bomin.todo.dto.AdminUserResponse;
import com.bomin.todo.dto.AdminUserUpdateRequest;
import com.bomin.todo.mapper.PasswordUserMapper;
import com.bomin.todo.model.PasswordUser;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminUserService {
    private final PasswordUserMapper userMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AdminUserService(PasswordUserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public List<AdminUserResponse> list() {
        return userMapper.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public AdminUserResponse create(AdminUserCreateRequest request) {
        PasswordUser user = new PasswordUser();
        user.setUsername(request.getUsername().trim());
        user.setPasswordHash(encoder.encode(request.getPassword()));
        userMapper.insert(user);
        PasswordUser created = userMapper.findById(user.getId());
        return toResponse(created);
    }

    public AdminUserResponse update(Long id, AdminUserUpdateRequest request) {
        PasswordUser existing = userMapper.findById(id);
        if (existing == null) {
            return null;
        }
        if ("admin".equals(existing.getUsername())) {
            return null;
        }
        String username = existing.getUsername();
        if (request.getUsername() != null && !request.getUsername().isBlank()) {
            username = request.getUsername().trim();
        }
        String passwordHash = existing.getPasswordHash();
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            passwordHash = encoder.encode(request.getPassword());
        }
        existing.setUsername(username);
        existing.setPasswordHash(passwordHash);
        userMapper.updateProfile(existing);
        PasswordUser updated = userMapper.findById(id);
        return toResponse(updated);
    }

    public boolean delete(Long id) {
        PasswordUser existing = userMapper.findById(id);
        if (existing == null) {
            return false;
        }
        if ("admin".equals(existing.getUsername())) {
            return false;
        }
        userMapper.delete(id);
        return true;
    }

    private AdminUserResponse toResponse(PasswordUser user) {
        if (user == null) {
            return null;
        }
        return new AdminUserResponse(
                user.getId(),
                user.getUsername(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
