package com.ai.springboot.constants;

/**
 * General application constants
 */
public final class ApplicationConstants {
    
    // Application info
    public static final String APPLICATION_NAME = "ChatGPT Clone";
    public static final String APPLICATION_VERSION = "1.0.0";
    public static final String APPLICATION_DESCRIPTION = "A ChatGPT clone built with Spring Boot and Spring AI";
    
    // Date/Time formats
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String TIME_FORMAT = "HH:mm:ss";
    
    // AI Service configuration
    public static final String DEFAULT_AI_MODEL = "gpt-3.5-turbo";
    public static final double DEFAULT_AI_TEMPERATURE = 0.7;
    public static final int DEFAULT_AI_MAX_TOKENS = 2000;
    public static final int AI_RESPONSE_TIMEOUT_SECONDS = 30;
    
    // Database configuration
    public static final String H2_CONSOLE_PATH = "/h2-console";
    public static final String DEFAULT_H2_URL = "jdbc:h2:mem:chatgpt_clone";
    public static final String DEFAULT_H2_USERNAME = "sa";
    public static final String DEFAULT_H2_PASSWORD = "";
    
    // Logging
    public static final String LOG_PATTERN = "%d{yyyy-MM-dd HH:mm:ss} - %msg%n";
    public static final String LOG_FILE_NAME = "chatgpt-clone.log";
    
    // Cache configuration
    public static final String CHAT_CACHE_NAME = "chats";
    public static final String MESSAGE_CACHE_NAME = "messages";
    public static final int DEFAULT_CACHE_TTL_MINUTES = 30;
    public static final int DEFAULT_CACHE_MAX_SIZE = 1000;
    
    // UI/UX
    public static final int MESSAGE_PREVIEW_LENGTH = 100;
    public static final String MESSAGE_PREVIEW_SUFFIX = "...";
    public static final String USER_MESSAGE_CSS_CLASS = "message-user";
    public static final String ASSISTANT_MESSAGE_CSS_CLASS = "message-assistant";
    
    // Environment files
    public static final String ENV_FILE_NAME = ".env";
    public static final String ENV_FILE_DIRECTORY = "./";
    
    // Success/Error messages
    public static final String ENV_LOADED_SUCCESS = "✅ Environment file loaded successfully!";
    public static final String ENV_LOAD_WARNING = "⚠️ Warning: Could not load .env file: %s";
    public static final String API_KEY_STATUS_SET = "SET";
    public static final String API_KEY_STATUS_NOT_SET = "NOT SET";
    
    private ApplicationConstants() {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }
}
