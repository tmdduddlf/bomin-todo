package com.bomin.todo.dto;

public class QuestSummaryResponse {
    private int stars;
    private int level;

    public QuestSummaryResponse() {
    }

    public QuestSummaryResponse(int stars, int level) {
        this.stars = stars;
        this.level = level;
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
