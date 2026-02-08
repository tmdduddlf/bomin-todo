package com.bomin.todo.dto;

public class PasswordUserResponse {
    private Long id;
    private String username;
    private int stars;
    private int level;

    public PasswordUserResponse() {
    }

    public PasswordUserResponse(Long id, String username, int stars, int level) {
        this.id = id;
        this.username = username;
        this.stars = stars;
        this.level = level;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getStars() {
        return stars;
    }

    public void setStars(int stars) {
        this.stars = stars;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }
}
