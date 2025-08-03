package com.ai.springboot.config;

import com.ai.springboot.constants.ApplicationConstants;
import com.ai.springboot.constants.SecurityConstants;
import io.github.cdimascio.dotenv.Dotenv;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Environment configuration manager
 * Extracted from Application.java following Extract Class refactoring
 */
@Component
public class EnvironmentConfigurer {
    
    private static final Logger logger = LoggerFactory.getLogger(EnvironmentConfigurer.class);
    
    private Dotenv dotenv;
    private boolean environmentLoaded = false;
    
    /**
     * Configure environment variables on application startup
     */
    @PostConstruct
    public void configureEnvironment() {
        logger.info("Configuring application environment...");
        
        loadEnvironmentVariables();
        validateCriticalConfiguration();
        logConfigurationStatus();
        
        logger.info("Environment configuration completed");
    }
    
    /**
     * Get environment variable value
     */
    public Optional<String> getEnvironmentVariable(String key) {
        if (!environmentLoaded || dotenv == null) {
            return Optional.ofNullable(System.getenv(key));
        }
        
        String value = dotenv.get(key);
        return Optional.ofNullable(value);
    }
    
    /**
     * Check if environment is properly configured
     */
    public boolean isEnvironmentConfigured() {
        return environmentLoaded && isOpenApiKeyConfigured();
    }
    
    /**
     * Get configuration status report
     */
    public ConfigurationStatus getConfigurationStatus() {
        return new ConfigurationStatus(
            environmentLoaded,
            isOpenApiKeyConfigured(),
            isDatabaseConfigured(),
            isCorsConfigured()
        );
    }
    
    // Private helper methods following Extract Method refactoring
    
    /**
     * Load environment variables from .env file
     */
    private void loadEnvironmentVariables() {
        try {
            dotenv = createDotenvConfiguration();
            applyEnvironmentVariables();
            environmentLoaded = true;
            
            logger.info(ApplicationConstants.ENV_LOADED_SUCCESS);
            
        } catch (Exception e) {
            handleEnvironmentLoadError(e);
        }
    }
    
    /**
     * Create Dotenv configuration
     */
    private Dotenv createDotenvConfiguration() {
        return Dotenv.configure()
                .directory(ApplicationConstants.ENV_FILE_DIRECTORY)
                .filename(ApplicationConstants.ENV_FILE_NAME)
                .ignoreIfMissing()
                .load();
    }
    
    /**
     * Apply environment variables to system properties
     */
    private void applyEnvironmentVariables() {
        if (dotenv == null) return;
        
        dotenv.entries().forEach(entry -> {
            String key = entry.getKey();
            String value = entry.getValue();
            
            if (value != null && !value.trim().isEmpty()) {
                System.setProperty(key, value);
                logger.debug("Set system property: {} = [PROTECTED]", key);
            }
        });
    }
    
    /**
     * Handle environment loading errors gracefully
     */
    private void handleEnvironmentLoadError(Exception e) {
        environmentLoaded = false;
        String message = String.format(ApplicationConstants.ENV_LOAD_WARNING, e.getMessage());
        logger.warn(message);
        
        // Application can continue without .env file
        logger.info("Application will continue with system environment variables");
    }
    
    /**
     * Validate critical configuration parameters
     */
    private void validateCriticalConfiguration() {
        if (!isOpenApiKeyConfigured()) {
            logger.warn("⚠️ OpenAI API key is not configured - AI functionality will be limited");
        }
        
        if (!isDatabaseConfigured()) {
            logger.info("📊 Using default database configuration");
        }
    }
    
    /**
     * Log current configuration status
     */
    private void logConfigurationStatus() {
        logger.info("🔑 OpenAI API Key: {}", getApiKeyStatus());
        logger.info("📊 Database: {}", getDatabaseStatus());
        logger.info("🌐 CORS: {}", getCorsStatus());
        logger.info("🔧 Environment loaded: {}", environmentLoaded);
    }
    
    /**
     * Check if OpenAI API key is configured
     */
    private boolean isOpenApiKeyConfigured() {
        return getEnvironmentVariable(SecurityConstants.OPENAI_API_KEY_ENV)
                .filter(key -> !key.trim().isEmpty() && !key.equals("your-openai-api-key"))
                .isPresent();
    }
    
    /**
     * Check if database is configured
     */
    private boolean isDatabaseConfigured() {
        return getEnvironmentVariable(SecurityConstants.DATABASE_URL_ENV).isPresent() ||
               getEnvironmentVariable(SecurityConstants.DATABASE_USERNAME_ENV).isPresent();
    }
    
    /**
     * Check if CORS is configured
     */
    private boolean isCorsConfigured() {
        return getEnvironmentVariable(SecurityConstants.CORS_ALLOWED_ORIGINS_ENV).isPresent();
    }
    
    /**
     * Get API key configuration status
     */
    private String getApiKeyStatus() {
        return isOpenApiKeyConfigured() ? 
            ApplicationConstants.API_KEY_STATUS_SET : 
            ApplicationConstants.API_KEY_STATUS_NOT_SET;
    }
    
    /**
     * Get database configuration status
     */
    private String getDatabaseStatus() {
        if (isDatabaseConfigured()) {
            return "Custom configuration";
        }
        return "Default H2 configuration";
    }
    
    /**
     * Get CORS configuration status
     */
    private String getCorsStatus() {
        return isCorsConfigured() ? "Custom origins" : "Default origins";
    }
    
    /**
     * Configuration status record
     */
    public record ConfigurationStatus(
        boolean environmentLoaded,
        boolean openApiKeyConfigured,
        boolean databaseConfigured,
        boolean corsConfigured
    ) {
        public boolean isFullyConfigured() {
            return environmentLoaded && openApiKeyConfigured;
        }
        
        public double getConfigurationScore() {
            int configuredCount = 0;
            int totalCount = 4;
            
            if (environmentLoaded) configuredCount++;
            if (openApiKeyConfigured) configuredCount++;
            if (databaseConfigured) configuredCount++;
            if (corsConfigured) configuredCount++;
            
            return (double) configuredCount / totalCount * 100;
        }
    }
}
