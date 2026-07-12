package com.bomin.todo.recommend.controller;

import com.bomin.todo.recommend.dto.RecommendDto.ErrorResponse;
import com.bomin.todo.recommend.dto.RecommendDto.ValidationError;
import com.bomin.todo.recommend.service.RecommendValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;

@RestControllerAdvice(basePackages = "com.bomin.todo.recommend")
public class RecommendErrorHandler {
    @ExceptionHandler(RecommendValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(RecommendValidationException error) {
        ErrorResponse body = new ErrorResponse(error.getMessage(), error.getErrors());
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(IllegalArgumentException error) {
        ErrorResponse body = new ErrorResponse(error.getMessage(), new ArrayList<ValidationError>());
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleConflict(IllegalStateException error) {
        ErrorResponse body = new ErrorResponse(error.getMessage(), new ArrayList<ValidationError>());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }
}
