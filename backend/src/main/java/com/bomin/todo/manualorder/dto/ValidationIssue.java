package com.bomin.todo.manualorder.dto;

public class ValidationIssue {
    private final String code;
    private final String message;

    private ValidationIssue(Builder builder) {
        this.code = builder.code;
        this.message = builder.message;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public static class Builder {
        private String code;
        private String message;

        public Builder code(String code) {
            this.code = code;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public ValidationIssue build() {
            return new ValidationIssue(this);
        }
    }
}
