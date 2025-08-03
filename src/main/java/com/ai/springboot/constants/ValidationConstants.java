package com.ai.springboot.constants;

/**
 * Constants for validation rules
 */
public final class ValidationConstants {
    
    // Chat validation
    public static final int MIN_CHAT_TITLE_LENGTH = 1;
    public static final int MAX_CHAT_TITLE_LENGTH = 255;
    public static final String DEFAULT_CHAT_TITLE = "New conversation";
    
    // Message validation  
    public static final int MIN_MESSAGE_CONTENT_LENGTH = 1;
    public static final int MAX_MESSAGE_CONTENT_LENGTH = 10000;
    
    // Search and pagination
    public static final int MAX_SEARCH_RESULTS = 100;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    
    // API limits
    public static final int MAX_CHATS_PER_USER = 1000;
    public static final int MAX_MESSAGES_PER_CHAT = 10000;
    
    // Validation messages
    public static final String CHAT_TITLE_BLANK_MESSAGE = "Chat title cannot be blank";
    public static final String CHAT_TITLE_SIZE_MESSAGE = "Chat title must be between " + 
        MIN_CHAT_TITLE_LENGTH + " and " + MAX_CHAT_TITLE_LENGTH + " characters";
    
    public static final String MESSAGE_CONTENT_BLANK_MESSAGE = "Message content cannot be blank";
    public static final String MESSAGE_CONTENT_SIZE_MESSAGE = "Message content must be between " + 
        MIN_MESSAGE_CONTENT_LENGTH + " and " + MAX_MESSAGE_CONTENT_LENGTH + " characters";
    
    public static final String MESSAGE_TYPE_NULL_MESSAGE = "Message type cannot be null";
    public static final String CHAT_ID_NULL_MESSAGE = "Chat ID cannot be null";
    
    private ValidationConstants() {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }
}
