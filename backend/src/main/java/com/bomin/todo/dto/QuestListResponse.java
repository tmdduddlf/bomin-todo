package com.bomin.todo.dto;

import com.bomin.todo.model.QuestTask;

import java.util.List;

public class QuestListResponse {
    private QuestSummaryResponse summary;
    private List<QuestTask> tasks;

    public QuestListResponse() {
    }

    public QuestListResponse(QuestSummaryResponse summary, List<QuestTask> tasks) {
        this.summary = summary;
        this.tasks = tasks;
    }

    public QuestSummaryResponse getSummary() {
        return summary;
    }

    public void setSummary(QuestSummaryResponse summary) {
        this.summary = summary;
    }

    public List<QuestTask> getTasks() {
        return tasks;
    }

    public void setTasks(List<QuestTask> tasks) {
        this.tasks = tasks;
    }
}
