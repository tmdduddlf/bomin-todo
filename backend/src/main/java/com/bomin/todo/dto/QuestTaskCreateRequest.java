package com.bomin.todo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class QuestTaskCreateRequest {
    @NotBlank
    @Size(max = 200)
    private String title;

    @NotBlank
    @Size(max = 50)
    private String category;

    @NotNull
    @Min(30)
    private Integer timeLimitSec;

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
}
