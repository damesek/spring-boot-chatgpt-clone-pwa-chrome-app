package com.ai.springboot.dto;

import com.ai.springboot.constants.ValidationConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new chat
 */
public record CreateChatRequest(
    @NotBlank(message = ValidationConstants.CHAT_TITLE_BLANK_MESSAGE)
    @Size(min = ValidationConstants.MIN_CHAT_TITLE_LENGTH, 
          max = ValidationConstants.MAX_CHAT_TITLE_LENGTH, 
          message = ValidationConstants.CHAT_TITLE_SIZE_MESSAGE)
    String title
) {
    
    /**
     * Constructor with default title handling
     */
    public CreateChatRequest {
        if (title == null || title.trim().isEmpty()) {
            title = ValidationConstants.DEFAULT_CHAT_TITLE;
        } else {
            title = title.trim();
        }
    }
    
    /**
     * Factory method for creating request with default title
     */
    public static CreateChatRequest withDefaultTitle() {
        return new CreateChatRequest(ValidationConstants.DEFAULT_CHAT_TITLE);
    }
}
