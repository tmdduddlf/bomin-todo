package com.bomin.todo.dto;

import java.util.List;

public class TempImageUploadResponse {
    private List<TempImageUploadItem> items;
    private List<TempImageUploadFailure> failures;
    private String tempDirAbsolutePath;

    public List<TempImageUploadItem> getItems() {
        return items;
    }

    public void setItems(List<TempImageUploadItem> items) {
        this.items = items;
    }

    public List<TempImageUploadFailure> getFailures() {
        return failures;
    }

    public void setFailures(List<TempImageUploadFailure> failures) {
        this.failures = failures;
    }

    public String getTempDirAbsolutePath() {
        return tempDirAbsolutePath;
    }

    public void setTempDirAbsolutePath(String tempDirAbsolutePath) {
        this.tempDirAbsolutePath = tempDirAbsolutePath;
    }
}
