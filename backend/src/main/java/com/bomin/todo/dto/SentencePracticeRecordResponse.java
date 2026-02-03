package com.bomin.todo.dto;

import java.time.LocalDate;

public class SentencePracticeRecordResponse {
    private LocalDate date;
    private boolean done;

    public SentencePracticeRecordResponse() {
    }

    public SentencePracticeRecordResponse(LocalDate date, boolean done) {
        this.date = date;
        this.done = done;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }
}
