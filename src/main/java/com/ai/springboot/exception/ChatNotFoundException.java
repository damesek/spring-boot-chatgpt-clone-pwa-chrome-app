package com.ai.springboot.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a chat is not found
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ChatNotFoundException extends RuntimeException {
    
    public ChatNotFoundException(Long chatId) {
        super(String.format("Chat not found with id: %d", chatId));
    }
    
    public ChatNotFoundException(String message) {
        super(message);
    }
    
    public ChatNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
