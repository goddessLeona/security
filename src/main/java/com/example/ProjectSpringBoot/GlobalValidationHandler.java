package com.example.ProjectSpringBoot;

import com.example.ProjectSpringBoot.Controller.UsersController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalValidationHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalValidationHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationErrors (MethodArgumentNotValidException ex){

        logger.warn("Validation error caught in GlobalValidationHandler: {}", ex.getMessage());

        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(err-> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining(", "));

        ApiResponse<Void> errorResponse = new ApiResponse<>(
                "error",
                "Validation failed: " + errorMessage,
                null
        );

        return ResponseEntity.badRequest().body(errorResponse);
    }

}
