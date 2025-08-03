package com.ai.springboot.dto;

import com.ai.springboot.entity.Chat;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * Response DTO for Chat entity
 */
public record ChatResponse(
    Long id,
    String title,
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime createdAt,
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") 
    LocalDateTime updatedAt,
    
    int messageCount
) {
    
    /**
     * Factory method to create ChatResponse from Chat entity
     */
    public static ChatResponse from(Chat chat) {
        return new ChatResponse(
            chat.getId(),
            chat.getTitle(),
            chat.getCreatedAt(),
            chat.getUpdatedAt(),
            chat.getMessages() != null ? chat.getMessages().size() : 0
        );
    }
    
    /**
     * Check if chat is empty (no messages)
     */
    public boolean isEmpty() {
        return messageCount == 0;
    }
    
    /**
     * Get formatted creation date
     */
    public String getFormattedCreatedAt() {
        return createdAt.toString();
    }
}
