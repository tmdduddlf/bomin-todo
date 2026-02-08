package com.bomin.todo.service;

import com.bomin.todo.dto.PasswordAuthResponse;
import com.bomin.todo.dto.PasswordLoginRequest;
import com.bomin.todo.mapper.PasswordUserMapper;
import com.bomin.todo.model.PasswordUser;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PasswordAuthServiceTest {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Test
    void returnsStoredStarsAndLevelOnLogin() {
        PasswordUserMapper userMapper = mock(PasswordUserMapper.class);
        PasswordAuthService service = new PasswordAuthService(userMapper);

        PasswordUser user = new PasswordUser();
        user.setId(11L);
        user.setUsername("bomin");
        user.setPasswordHash(encoder.encode("pw1234"));
        user.setStars(0);
        user.setLevel(1);

        when(userMapper.findByUsername("bomin")).thenReturn(user);

        PasswordLoginRequest request = new PasswordLoginRequest();
        request.setUsername("bomin");
        request.setPassword("pw1234");

        PasswordAuthResponse response = service.loginOrRegister(request, new MockHttpSession());

        assertTrue(response.isLoggedIn());
        assertNotNull(response.getUser());
        assertEquals(0, response.getUser().getStars());
        assertEquals(1, response.getUser().getLevel());
    }

    @Test
    void normalizesLegacyStarsOnLoginResponse() {
        PasswordUserMapper userMapper = mock(PasswordUserMapper.class);
        PasswordAuthService service = new PasswordAuthService(userMapper);

        PasswordUser user = new PasswordUser();
        user.setId(12L);
        user.setUsername("legacy");
        user.setPasswordHash(encoder.encode("pw1234"));
        user.setStars(5);
        user.setLevel(1);

        when(userMapper.findByUsername("legacy")).thenReturn(user);

        PasswordLoginRequest request = new PasswordLoginRequest();
        request.setUsername("legacy");
        request.setPassword("pw1234");

        PasswordAuthResponse response = service.loginOrRegister(request, new MockHttpSession());

        assertTrue(response.isLoggedIn());
        assertNotNull(response.getUser());
        assertEquals(0, response.getUser().getStars());
        assertEquals(2, response.getUser().getLevel());
        verify(userMapper).normalizeProgress(12L);
    }

    @Test
    void returnsLoggedOutWhenSessionHasNoUser() {
        PasswordUserMapper userMapper = mock(PasswordUserMapper.class);
        PasswordAuthService service = new PasswordAuthService(userMapper);

        PasswordAuthResponse response = service.getSessionUser(new MockHttpSession());

        assertFalse(response.isLoggedIn());
        assertNull(response.getUser());
        verify(userMapper, never()).findById(any());
    }
}
