package com.ai.springboot.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * Standard error response DTO
 */
public record ErrorResponse(
    String code,
    String message,
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime timestamp,
    
    String path
) {
    
    /**
     * Constructor with current timestamp
     */
    public ErrorResponse(String code, String message, String path) {
        this(code, message, LocalDateTime.now(), path);
    }
    
    /**
     * Simple constructor for basic errors
     */
    public ErrorResponse(String code, String message) {
        this(code, message, LocalDateTime.now(), null);
    }
    
    /**
     * Factory method for validation errors
     */
    public static ErrorResponse validationError(String message) {
        return new ErrorResponse("VALIDATION_ERROR", message);
    }
    
    /**
     * Factory method for not found errors
     */
    public static ErrorResponse notFound(String resource, Object id) {
        return new ErrorResponse(
            "NOT_FOUND", 
            String.format("%s not found with id: %s", resource, id)
        );
    }
    
    /**
     * Factory method for service errors
     */
    public static ErrorResponse serviceError(String message) {
        return new ErrorResponse("SERVICE_ERROR", message);
    }
    
    /**
     * Factory method for AI service errors
     */
    public static ErrorResponse aiServiceError(String message) {
        return new ErrorResponse("AI_SERVICE_ERROR", message);
    }
}
