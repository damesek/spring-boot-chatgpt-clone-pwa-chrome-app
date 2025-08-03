package com.ai.springboot;

import com.ai.springboot.constants.ApplicationConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for ChatGPT Clone
 * Refactored to follow Single Responsibility Principle
 * Environment configuration is now handled by EnvironmentConfigurer
 */
@SpringBootApplication
public class Application {
    
    private static final Logger logger = LoggerFactory.getLogger(Application.class);

    /**
     * Application entry point
     * Clean and focused on single responsibility: starting the application
     */
    public static void main(String[] args) {
        logger.info("Starting {} v{}", 
                   ApplicationConstants.APPLICATION_NAME, 
                   ApplicationConstants.APPLICATION_VERSION);
        
        try {
            SpringApplication application = createSpringApplication();
            configureApplication(application);
            application.run(args);
            
            logger.info("✅ {} started successfully!", ApplicationConstants.APPLICATION_NAME);
            
        } catch (Exception e) {
            logger.error("❌ Failed to start application", e);
            System.exit(1);
        }
    }
    
    /**
     * Create Spring application instance
     */
    private static SpringApplication createSpringApplication() {
        return new SpringApplication(Application.class);
    }
    
    /**
     * Configure Spring application
     */
    private static void configureApplication(SpringApplication application) {
        // Add any additional application configuration here if needed
        // Environment configuration is handled by @Component EnvironmentConfigurer
        
        // Set application properties
        System.setProperty("spring.application.name", ApplicationConstants.APPLICATION_NAME);
        
        // Enable configuration processing
        application.setLogStartupInfo(true);
        application.setRegisterShutdownHook(true);
    }
}
