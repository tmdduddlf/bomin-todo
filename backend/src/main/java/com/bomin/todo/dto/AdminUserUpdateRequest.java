package com.bomin.todo.dto;

import jakarta.validation.constraints.Size;

public class AdminUserUpdateRequest {
    @Size(max = 50)
    private String username;

    @Size(min = 1, max = 100)
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
