package com.ai.springboot.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when validation fails
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ValidationException extends RuntimeException {
    
    public ValidationException(String message) {
        super(message);
    }
    
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Factory method for invalid chat title
     */
    public static ValidationException invalidChatTitle(String title) {
        return new ValidationException(
            String.format("Invalid chat title: '%s'. Title must be between 1 and 255 characters", title)
        );
    }
    
    /**
     * Factory method for invalid message content
     */
    public static ValidationException invalidMessageContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            return new ValidationException("Message content cannot be empty");
        }
        return new ValidationException(
            String.format("Invalid message content. Content must be between 1 and 10000 characters, got: %d", 
                content.length())
        );
    }
    
    /**
     * Factory method for missing required fields
     */
    public static ValidationException missingRequiredField(String fieldName) {
        return new ValidationException(String.format("Required field '%s' is missing", fieldName));
    }
}
