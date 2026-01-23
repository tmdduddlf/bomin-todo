package com.bomin.todo.patchbook;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "patchbook")
public class PatchbookProperties {
    // [PATCH:insurance-premium-period-sheet] configuration holder for patchbook feature
    private boolean enabled = false;
    private String root = "./patches";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getRoot() {
        return root;
    }

    public void setRoot(String root) {
        this.root = root;
    }
}
