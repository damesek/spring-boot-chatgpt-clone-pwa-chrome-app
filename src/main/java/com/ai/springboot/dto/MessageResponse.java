package com.ai.springboot.dto;

import com.ai.springboot.entity.Message;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * Response DTO for Message entity
 */
public record MessageResponse(
    Long id,
    Message.MessageType type,
    String content,
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime createdAt,
    
    Long chatId
) {
    
    /**
     * Factory method to create MessageResponse from Message entity
     */
    public static MessageResponse from(Message message) {
        return new MessageResponse(
            message.getId(),
            message.getType(),
            message.getContent(),
            message.getCreatedAt(),
            message.getChat() != null ? message.getChat().getId() : null
        );
    }
    
    /**
     * Check if this is a user message
     */
    public boolean isUserMessage() {
        return Message.MessageType.USER.equals(type);
    }
    
    /**
     * Check if this is an assistant message
     */
    public boolean isAssistantMessage() {
        return Message.MessageType.ASSISTANT.equals(type);
    }
    
    /**
     * Get CSS class for styling
     */
    public String getCssClass() {
        return isUserMessage() ? "message-user" : "message-assistant";
    }
    
    /**
     * Get display name for message type
     */
    public String getTypeDisplayName() {
        return type.name().toLowerCase();
    }
    
    /**
     * Get content preview (first 100 characters)
     */
    public String getContentPreview() {
        if (content == null) return "";
        return content.length() > 100 ? content.substring(0, 100) + "..." : content;
    }
}
