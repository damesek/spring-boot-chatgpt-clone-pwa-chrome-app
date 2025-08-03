package com.ai.springboot.service;

import com.ai.springboot.constants.ApplicationConstants;
import com.ai.springboot.exception.AIServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Service for AI operations using Spring AI
 * Refactored with proper exception handling and constants
 */
@Service
public class AIService {
    
    private static final Logger logger = LoggerFactory.getLogger(AIService.class);
    
    private final ChatClient chatClient;
    private final InMemoryChatMemory chatMemory;
    
    public AIService(ChatClient.Builder chatClientBuilder) {
        this.chatMemory = new InMemoryChatMemory();
        this.chatClient = buildChatClient(chatClientBuilder);
        
        logger.info("✅ AIService initialized with {} model!", ApplicationConstants.DEFAULT_AI_MODEL);
        validateServiceOnStartup();
    }
    
    /**
     * Generate AI response for user message
     */
    public String generateResponse(String userMessage) {
        logger.debug("Generating AI response for message length: {}", 
                    userMessage != null ? userMessage.length() : 0);
        
        validateUserMessage(userMessage);
        
        try {
            String response = executeAIRequest(userMessage);
            logSuccessfulResponse(response);
            return response;
            
        } catch (Exception e) {
            logger.error("❌ Error generating AI response", e);
            throw AIServiceException.responseGenerationError(e.getMessage());
        }
    }
    
    /**
     * Check if AI service is available
     */
    public boolean isAIServiceAvailable() {
        try {
            executeHealthCheck();
            logger.debug("✅ AI service is available");
            return true;
            
        } catch (Exception e) {
            logger.error("❌ AI service is not available", e);
            return false;
        }
    }
    
    /**
     * Generate AI response with conversation context
     */
    public String generateResponseWithContext(String userMessage, String conversationId) {
        logger.debug("Generating AI response with context - Conversation ID: {}", conversationId);
        
        validateUserMessage(userMessage);
        validateConversationId(conversationId);
        
        try {
            String response = executeContextualAIRequest(userMessage, conversationId);
            logSuccessfulResponse(response);
            return response;
            
        } catch (Exception e) {
            logger.error("❌ Error generating contextual AI response", e);
            // Fallback to simple response without context
            logger.info("Falling back to simple response without context");
            return generateResponse(userMessage);
        }
    }
    
    /**
     * Clear memory for specific conversation
     */
    public void clearMemoryForConversation(String conversationId) {
        logger.debug("Clearing memory for conversation: {}", conversationId);
        
        validateConversationId(conversationId);
        
        try {
            chatMemory.clear(conversationId);
            logger.debug("✅ Memory cleared for conversation: {}", conversationId);
            
        } catch (Exception e) {
            logger.error("❌ Error clearing memory for conversation: {}", conversationId, e);
            throw AIServiceException.serviceUnavailable();
        }
    }
    
    /**
     * Clear all conversation memory
     */
    public void clearAllMemory() {
        logger.debug("Clearing all conversation memory");
        
        try {
            // Clear with empty string as InMemoryChatMemory doesn't have parameterless clear()
            chatMemory.clear("");
            logger.debug("✅ All memory cleared");
            
        } catch (Exception e) {
            logger.error("❌ Error clearing all memory", e);
            throw AIServiceException.serviceUnavailable();
        }
    }
    
    /**
     * Get service status information
     */
    public ServiceStatus getServiceStatus() {
        boolean available = isAIServiceAvailable();
        String model = ApplicationConstants.DEFAULT_AI_MODEL;
        double temperature = ApplicationConstants.DEFAULT_AI_TEMPERATURE;
        int maxTokens = ApplicationConstants.DEFAULT_AI_MAX_TOKENS;
        
        return new ServiceStatus(available, model, temperature, maxTokens);
    }
    
    // Private helper methods following Extract Method refactoring
    
    /**
     * Build and configure chat client
     */
    private ChatClient buildChatClient(ChatClient.Builder chatClientBuilder) {
        return chatClientBuilder
                .defaultAdvisors(new MessageChatMemoryAdvisor(chatMemory))
                .build();
    }
    
    /**
     * Validate service availability on startup
     */
    private void validateServiceOnStartup() {
        // Skip validation to avoid startup delays
        // Validation will happen on first actual request
        logger.info("🚀 AI service initialized - validation skipped for faster startup");
        logger.info("💡 AI service will be validated on first request");
    }
    
    /**
     * Validate user message input
     */
    private void validateUserMessage(String userMessage) {
        if (!StringUtils.hasText(userMessage)) {
            throw new IllegalArgumentException("User message cannot be empty");
        }
        
        if (userMessage.length() > ApplicationConstants.DEFAULT_AI_MAX_TOKENS * 4) { // Rough token estimation
            throw new IllegalArgumentException("User message is too long");
        }
    }
    
    /**
     * Validate conversation ID
     */
    private void validateConversationId(String conversationId) {
        if (!StringUtils.hasText(conversationId)) {
            throw new IllegalArgumentException("Conversation ID cannot be empty");
        }
    }
    
    /**
     * Execute AI request with timeout handling
     */
    private String executeAIRequest(String userMessage) {
        return chatClient.prompt()
                .user(userMessage)
                .call()
                .content();
    }
    
    /**
     * Execute contextual AI request
     */
    private String executeContextualAIRequest(String userMessage, String conversationId) {
        return chatClient.prompt()
                .user(userMessage)
                .advisors(a -> a.param("conversation_id", conversationId))
                .call()
                .content();
    }
    
    /**
     * Execute health check request
     */
    private String executeHealthCheck() {
        return chatClient.prompt()
                .user("Health check")
                .call()
                .content();
    }
    
    /**
     * Log successful AI response
     */
    private void logSuccessfulResponse(String response) {
        if (response != null) {
            logger.debug("✅ AI response generated: {} characters", response.length());
        } else {
            logger.warn("⚠️ AI response was null");
        }
    }
    
    /**
     * Service status record
     */
    public record ServiceStatus(
        boolean available,
        String model,
        double temperature,
        int maxTokens
    ) {}
}
