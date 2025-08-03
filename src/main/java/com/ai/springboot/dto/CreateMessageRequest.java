package com.ai.springboot.dto;

import com.ai.springboot.constants.ValidationConstants;
import com.ai.springboot.entity.Message;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new message
 */
public record CreateMessageRequest(
    @NotNull(message = ValidationConstants.CHAT_ID_NULL_MESSAGE)
    Long chatId,
    
    @NotNull(message = ValidationConstants.MESSAGE_TYPE_NULL_MESSAGE)
    Message.MessageType type,
    
    @NotBlank(message = ValidationConstants.MESSAGE_CONTENT_BLANK_MESSAGE)
    @Size(min = ValidationConstants.MIN_MESSAGE_CONTENT_LENGTH, 
          max = ValidationConstants.MAX_MESSAGE_CONTENT_LENGTH, 
          message = ValidationConstants.MESSAGE_CONTENT_SIZE_MESSAGE)
    String content
) {
    
    /**
     * Constructor with content trimming
     */
    public CreateMessageRequest {
        if (content != null) {
            content = content.trim();
        }
    }
    
    /**
     * Factory method for user messages
     */
    public static CreateMessageRequest userMessage(Long chatId, String content) {
        return new CreateMessageRequest(chatId, Message.MessageType.USER, content);
    }
    
    /**
     * Factory method for assistant messages
     */
    public static CreateMessageRequest assistantMessage(Long chatId, String content) {
        return new CreateMessageRequest(chatId, Message.MessageType.ASSISTANT, content);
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
}
