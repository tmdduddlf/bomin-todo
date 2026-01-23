package com.bomin.todo.patchbook.dto;

public class PatchbookFileEntry {
    // [PATCH:insurance-premium-period-sheet] file DTO for patchbook detail
    private final String path;
    private final String content;

    public PatchbookFileEntry(String path, String content) {
        this.path = path;
        this.content = content;
    }

    public String getPath() {
        return path;
    }

    public String getContent() {
        return content;
    }
}
