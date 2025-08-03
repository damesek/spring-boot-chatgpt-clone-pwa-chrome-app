package com.ai.springboot.dto;

import com.ai.springboot.constants.ValidationConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating chat title
 */
public record UpdateChatRequest(
    @NotBlank(message = ValidationConstants.CHAT_TITLE_BLANK_MESSAGE)
    @Size(min = ValidationConstants.MIN_CHAT_TITLE_LENGTH, 
          max = ValidationConstants.MAX_CHAT_TITLE_LENGTH, 
          message = ValidationConstants.CHAT_TITLE_SIZE_MESSAGE)
    String title
) {
    
    /**
     * Constructor with title trimming
     */
    public UpdateChatRequest {
        if (title != null) {
            title = title.trim();
        }
    }
}
