package com.bomin.todo.manualorder.dto;

import java.util.Collections;
import java.util.List;

public class ManualOrderResponse {
    private final ManualOrderSummary summary;
    private final List<ManualOrderItem> orders;
    private final List<ValidationIssue> errors;
    private final List<ValidationIssue> warnings;

    private ManualOrderResponse(Builder builder) {
        this.summary = builder.summary;
        this.orders = builder.orders == null ? Collections.emptyList() : builder.orders;
        this.errors = builder.errors == null ? Collections.emptyList() : builder.errors;
        this.warnings = builder.warnings == null ? Collections.emptyList() : builder.warnings;
    }

    public static Builder builder() {
        return new Builder();
    }

    public ManualOrderSummary getSummary() {
        return summary;
    }

    public List<ManualOrderItem> getOrders() {
        return orders;
    }

    public List<ValidationIssue> getErrors() {
        return errors;
    }

    public List<ValidationIssue> getWarnings() {
        return warnings;
    }

    public static class Builder {
        private ManualOrderSummary summary;
        private List<ManualOrderItem> orders;
        private List<ValidationIssue> errors;
        private List<ValidationIssue> warnings;

        public Builder summary(ManualOrderSummary summary) {
            this.summary = summary;
            return this;
        }

        public Builder orders(List<ManualOrderItem> orders) {
            this.orders = orders;
            return this;
        }

        public Builder errors(List<ValidationIssue> errors) {
            this.errors = errors;
            return this;
        }

        public Builder warnings(List<ValidationIssue> warnings) {
            this.warnings = warnings;
            return this;
        }

        public ManualOrderResponse build() {
            return new ManualOrderResponse(this);
        }
    }
}
