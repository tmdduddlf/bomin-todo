package com.bomin.todo.service;

import com.bomin.todo.dto.PasswordAuthResponse;
import com.bomin.todo.dto.PasswordLoginRequest;
import com.bomin.todo.dto.PasswordUserResponse;
import com.bomin.todo.mapper.PasswordUserMapper;
import com.bomin.todo.model.PasswordUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordAuthService {
    private static final String SESSION_KEY = "passwordUserId";

    private final PasswordUserMapper userMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public PasswordAuthService(PasswordUserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public PasswordAuthResponse loginOrRegister(PasswordLoginRequest request, HttpSession session) {
        String username = request.getUsername().trim();
        if ("admin".equals(username) && !"admin".equals(request.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        PasswordUser user = userMapper.findByUsername(username);
        if (user == null) {
            user = new PasswordUser();
            user.setUsername(username);
            user.setPasswordHash(encoder.encode(request.getPassword()));
            userMapper.insert(user);
        } else if (!encoder.matches(request.getPassword(), user.getPasswordHash())) {
            if ("admin".equals(username) && "admin".equals(request.getPassword())) {
                user.setPasswordHash(encoder.encode(request.getPassword()));
                userMapper.update(user);
            } else {
                throw new IllegalArgumentException("Invalid credentials");
            }
        }

        session.setAttribute(SESSION_KEY, user.getId());
        return buildResponse(user);
    }

    public PasswordAuthResponse getSessionUser(HttpSession session) {
        Long userId = getSessionUserId(session);
        if (userId == null) {
            return new PasswordAuthResponse(false, null);
        }
        PasswordUser user = userMapper.findById(userId);
        if (user == null) {
            session.removeAttribute(SESSION_KEY);
            return new PasswordAuthResponse(false, null);
        }
        return buildResponse(user);
    }

    public PasswordAuthResponse logout(HttpSession session) {
        session.removeAttribute(SESSION_KEY);
        return new PasswordAuthResponse(false, null);
    }

    public Long getSessionUserId(HttpSession session) {
        Object value = session.getAttribute(SESSION_KEY);
        if (value instanceof Long) {
            return (Long) value;
        }
        if (value instanceof Integer) {
            return ((Integer) value).longValue();
        }
        return null;
    }

    public PasswordUser requireAdmin(HttpSession session) {
        Long userId = getSessionUserId(session);
        if (userId == null) {
            return null;
        }
        PasswordUser user = userMapper.findById(userId);
        if (user == null) {
            return null;
        }
        if (!"admin".equals(user.getUsername())) {
            return null;
        }
        return user;
    }

    private PasswordAuthResponse buildResponse(PasswordUser user) {
        int stars = Math.max(0, user.getStars());
        int level = Math.max(0, user.getLevel());
        if (stars >= 5) {
            level += stars / 5;
            stars = stars % 5;
            userMapper.normalizeProgress(user.getId());
        }
        PasswordUserResponse userResponse = new PasswordUserResponse(
                user.getId(),
                user.getUsername(),
                stars,
                level
        );
        return new PasswordAuthResponse(true, userResponse);
    }
}
