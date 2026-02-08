package com.bomin.todo.dto;

public class PasswordAuthResponse {
    private boolean loggedIn;
    private PasswordUserResponse user;

    public PasswordAuthResponse() {
    }

    public PasswordAuthResponse(boolean loggedIn, PasswordUserResponse user) {
        this.loggedIn = loggedIn;
        this.user = user;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    public void setLoggedIn(boolean loggedIn) {
        this.loggedIn = loggedIn;
    }

    public PasswordUserResponse getUser() {
        return user;
    }

    public void setUser(PasswordUserResponse user) {
        this.user = user;
    }
}
