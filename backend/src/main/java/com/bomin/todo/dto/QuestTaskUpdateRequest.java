package com.bomin.todo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public class QuestTaskUpdateRequest {
    @Size(max = 200)
    private String title;

    @Size(max = 50)
    private String category;

    @Min(30)
    private Integer timeLimitSec;

    private Boolean completed;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getTimeLimitSec() {
        return timeLimitSec;
    }

    public void setTimeLimitSec(Integer timeLimitSec) {
        this.timeLimitSec = timeLimitSec;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }
}
