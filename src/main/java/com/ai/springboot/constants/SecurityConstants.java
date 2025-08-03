package com.ai.springboot.constants;

/**
 * Constants for security configuration
 */
public final class SecurityConstants {
    
    // CORS configuration
    public static final String DEFAULT_ALLOWED_ORIGINS = "http://localhost:3000,http://localhost:8080";
    public static final String[] DEFAULT_ALLOWED_METHODS = {"GET", "POST", "PUT", "DELETE", "OPTIONS"};
    public static final String[] DEFAULT_ALLOWED_HEADERS = {"*"};
    public static final boolean DEFAULT_ALLOW_CREDENTIALS = true;
    public static final long DEFAULT_MAX_AGE = 3600;
    
    // API endpoints
    public static final String API_BASE_PATH = "/api";
    public static final String CHAT_API_PATH = API_BASE_PATH + "/chats";
    public static final String MESSAGE_API_PATH = "/messages";
    public static final String SEARCH_API_PATH = "/search";
    
    // Health check endpoints
    public static final String HEALTH_CHECK_PATH = "/actuator/health";
    public static final String DEBUG_CONFIG_PATH = "/debug/config";
    public static final String AI_TEST_PATH = "/test/ai";
    
    // Rate limiting
    public static final int DEFAULT_RATE_LIMIT_REQUESTS = 100;
    public static final int DEFAULT_RATE_LIMIT_DURATION_MINUTES = 1;
    
    // Environment variables
    public static final String OPENAI_API_KEY_ENV = "SPRING_AI_OPENAI_API_KEY";
    public static final String DATABASE_URL_ENV = "DATABASE_URL";
    public static final String DATABASE_USERNAME_ENV = "DATABASE_USERNAME";
    public static final String DATABASE_PASSWORD_ENV = "DATABASE_PASSWORD";
    public static final String CORS_ALLOWED_ORIGINS_ENV = "CORS_ALLOWED_ORIGINS";
    
    private SecurityConstants() {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }
}
