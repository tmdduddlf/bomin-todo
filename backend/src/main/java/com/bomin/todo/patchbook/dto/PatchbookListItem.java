package com.bomin.todo.patchbook.dto;

import java.util.List;

public class PatchbookListItem {
    // [PATCH:insurance-premium-period-sheet] list DTO for patchbook cards
    private final String slug;
    private final String displayTitle;
    private final String title;
    private final String request;
    private final String date;
    private final List<String> tags;
    private final String demoRoute;

    public PatchbookListItem(
            String slug,
            String displayTitle,
            String title,
            String request,
            String date,
            List<String> tags,
            String demoRoute
    ) {
        this.slug = slug;
        this.displayTitle = displayTitle;
        this.title = title;
        this.request = request;
        this.date = date;
        this.tags = tags;
        this.demoRoute = demoRoute;
    }

    public String getSlug() {
        return slug;
    }

    public String getDisplayTitle() {
        return displayTitle;
    }

    public String getTitle() {
        return title;
    }

    public String getRequest() {
        return request;
    }

    public String getDate() {
        return date;
    }

    public List<String> getTags() {
        return tags;
    }

    public String getDemoRoute() {
        return demoRoute;
    }
}
