package com.ai.springboot.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when AI service encounters an error
 */
@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class AIServiceException extends RuntimeException {
    
    public AIServiceException(String message) {
        super(message);
    }
    
    public AIServiceException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Factory method for API key related errors
     */
    public static AIServiceException apiKeyError() {
        return new AIServiceException("OpenAI API key is not configured or invalid");
    }
    
    /**
     * Factory method for response generation errors
     */
    public static AIServiceException responseGenerationError(String details) {
        return new AIServiceException("Failed to generate AI response: " + details);
    }
    
    /**
     * Factory method for service unavailable errors
     */
    public static AIServiceException serviceUnavailable() {
        return new AIServiceException("AI service is currently unavailable");
    }
}
