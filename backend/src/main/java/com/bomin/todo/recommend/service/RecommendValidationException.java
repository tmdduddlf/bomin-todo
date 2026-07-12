package com.bomin.todo.recommend.service;

import com.bomin.todo.recommend.dto.RecommendDto.ValidationError;

import java.util.List;

public class RecommendValidationException extends RuntimeException {
    private final List<ValidationError> errors;

    public RecommendValidationException(String message, List<ValidationError> errors) {
        super(message);
        this.errors = errors;
    }

    public List<ValidationError> getErrors() {
        return errors;
    }
}
