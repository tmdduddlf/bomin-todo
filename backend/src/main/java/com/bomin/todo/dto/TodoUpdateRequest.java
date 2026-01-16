package com.bomin.todo.dto;

import jakarta.validation.constraints.NotBlank;

public class TodoUpdateRequest {
    @NotBlank
    private String title;

    private Boolean completed;
    private String priority;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }
}
