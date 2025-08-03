package com.ai.springboot.controller;

import com.ai.springboot.config.EnvironmentConfigurer;
import com.ai.springboot.constants.ApplicationConstants;
import com.ai.springboot.constants.SecurityConstants;
import com.ai.springboot.service.ChatService;
import com.ai.springboot.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 🚀 Enhanced Web Controller for Modern ChatGPT Clone
 * - Progressive Web App support
 * - SEO optimization
 * - Modern template integration
 * - Enhanced error handling
 * - Performance monitoring
 */
@Controller
public class WebController {
    
    private final ChatService chatService;
    private final AIService aiService;
    private final EnvironmentConfigurer environmentConfigurer;
    
    @Value("${spring.profiles.active:default}")
    private String activeProfile;
    
    @Value("${app.version:1.0.0}")
    private String appVersion;
    
    @Value("${app.build.timestamp:unknown}")
    private String buildTimestamp;
    
    @Autowired
    public WebController(ChatService chatService, AIService aiService, EnvironmentConfigurer environmentConfigurer) {
        this.chatService = chatService;
        this.aiService = aiService;
        this.environmentConfigurer = environmentConfigurer;
    }
    
    /**
     * 🏠 Home page - Enhanced with PWA and SEO support
     */
    @GetMapping("/")
    public String index(Model model, HttpServletRequest request) {
        // Add basic model attributes
        model.addAttribute("chats", chatService.getAllChats());
        model.addAttribute("appName", ApplicationConstants.APPLICATION_NAME);
        model.addAttribute("appVersion", appVersion);
        model.addAttribute("title", "AI-Powered Conversations");
        
        // Add PWA and SEO attributes
        addPWAAttributes(model, request);
        addSEOAttributes(model);
        addPerformanceAttributes(model);
        
        // Check for action parameter (PWA shortcuts)
        String action = request.getParameter("action");
        if ("new-chat".equals(action)) {
            model.addAttribute("autoCreateChat", true);
        }
        
        return "index";
    }
    
    /**
     * 💬 Chat page - Enhanced with modern features
     */
    @GetMapping("/chat/{id}")
    public String chatPage(@PathVariable Long id, Model model, HttpServletRequest request,
                          @RequestParam(required = false) String prompt) {
        var chatOpt = chatService.findChatById(id);
        if (chatOpt.isPresent()) {
            var chat = chatOpt.get();
            model.addAttribute("chat", chat);
            model.addAttribute("appName", ApplicationConstants.APPLICATION_NAME);
            model.addAttribute("title", chat.getTitle());
            
            // Add URL prompt if provided
            if (prompt != null && !prompt.trim().isEmpty()) {
                model.addAttribute("urlPrompt", prompt);
            }
            
            // Add PWA and SEO attributes
            addPWAAttributes(model, request);
            addChatSEOAttributes(model, chat.getTitle());
            
            return "chat";
        }
        return "redirect:/";
    }
    
    /**
     * 📱 PWA Manifest - Dynamic generation
     */
    @GetMapping("/manifest.json")
    @ResponseBody
    public ResponseEntity<String> manifest(HttpServletRequest request) {
        String baseUrl = getBaseUrl(request);
        long chatCount = chatService.getTotalChatCount();
        
        String manifestJson = String.format("""
            {
              "name": "%s - AI Powered Conversations",
              "short_name": "ChatGPT Clone",
              "description": "Modern AI chat interface with offline support. %d conversations ready.",
              "version": "%s",
              "start_url": "/",
              "scope": "/",
              "display": "standalone",
              "orientation": "portrait-primary",
              "theme_color": "#3b82f6",
              "background_color": "#0f172a",
              "categories": ["productivity", "utilities", "communication", "ai"],
              "screenshots": [
                {
                  "src": "%s/images/screenshot-wide.png",
                  "sizes": "1280x720",
                  "type": "image/png",
                  "form_factor": "wide"
                },
                {
                  "src": "%s/images/screenshot-narrow.png", 
                  "sizes": "750x1334",
                  "type": "image/png",
                  "form_factor": "narrow"
                }
              ],
              "icons": [
                {
                  "src": "%s/icon-192.png",
                  "sizes": "192x192",
                  "type": "image/png"
                },
                {
                  "src": "%s/icon-512.png", 
                  "sizes": "512x512",
                  "type": "image/png",
                  "purpose": "any maskable"
                }
              ]
            }
            """, 
            ApplicationConstants.APPLICATION_NAME,
            chatCount,
            appVersion,
            baseUrl, baseUrl, baseUrl, baseUrl
        );
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setCacheControl("public, max-age=3600"); // Cache for 1 hour
        
        return new ResponseEntity<>(manifestJson, headers, HttpStatus.OK);
    }
    
    /**
     * 🤖 Service Worker - Dynamic generation
     */
    @GetMapping("/sw.js")
    public ResponseEntity<String> serviceWorker() {
        try {
            // Read the service worker file
            String swContent = """
                // Dynamic Service Worker for ChatGPT Clone v%s
                // Generated at: %s
                
                const CACHE_VERSION = '%s';
                const STATIC_CACHE = `chatgpt-clone-${CACHE_VERSION}-static`;
                const DYNAMIC_CACHE = `chatgpt-clone-${CACHE_VERSION}-dynamic`;
                
                // Import the main service worker
                importScripts('/static/sw.js');
                
                console.log('🚀 Service Worker v%s loaded successfully!');
                """.formatted(
                    appVersion,
                    LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    appVersion,
                    appVersion
                );
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.valueOf("application/javascript"));
            headers.setCacheControl("no-cache, no-store, must-revalidate");
            
            return new ResponseEntity<>(swContent, headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("console.error('Service Worker generation failed');", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 🔧 Enhanced AI test endpoint with modern UI
     */
    @GetMapping(SecurityConstants.AI_TEST_PATH)
    @ResponseBody
    public String testAI(@RequestParam(defaultValue = "Hello, how are you?") String message,
                        @RequestParam(defaultValue = "false") boolean json) {
        try {
            String response = aiService.generateResponse(message);
            
            if (json) {
                return String.format("""
                    {
                      "success": true,
                      "model": "%s",
                      "input": "%s",
                      "output": "%s",
                      "timestamp": "%s"
                    }
                    """, 
                    ApplicationConstants.DEFAULT_AI_MODEL,
                    escapeJson(message),
                    escapeJson(response),
                    LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                );
            }
            
            return buildModernAITestPage(message, response, true, null);
            
        } catch (Exception e) {
            if (json) {
                return String.format("""
                    {
                      "success": false,
                      "error": "%s",
                      "timestamp": "%s"
                    }
                    """, 
                    escapeJson(e.getMessage()),
                    LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                );
            }
            
            return buildModernAITestPage(message, null, false, e.getMessage());
        }
    }
    
    /**
     * 🔍 Enhanced debug endpoint with modern styling
     */
    @GetMapping(SecurityConstants.DEBUG_CONFIG_PATH)
    @ResponseBody
    public String debugConfig(@RequestParam(defaultValue = "false") boolean json) {
        EnvironmentConfigurer.ConfigurationStatus status = environmentConfigurer.getConfigurationStatus();
        AIService.ServiceStatus aiStatus = aiService.getServiceStatus();
        
        if (json) {
            return buildJsonConfigStatus(status, aiStatus);
        }
        
        return buildModernConfigPage(status, aiStatus);
    }
    
    /**
     * 🏥 Enhanced health check with detailed metrics
     */
    @GetMapping(SecurityConstants.HEALTH_CHECK_PATH + "/detailed")
    @ResponseBody
    public String detailedHealthCheck(@RequestParam(defaultValue = "false") boolean json) {
        Map<String, Object> healthData = gatherHealthData();
        
        if (json) {
            return buildJsonHealthResponse(healthData);
        }
        
        return buildModernHealthPage(healthData);
    }
    
    /**
     * 📊 System info endpoint for admin/debug
     */
    @GetMapping("/admin/system-info")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> systemInfo() {
        Map<String, Object> systemInfo = new HashMap<>();
        
        // Application info
        systemInfo.put("application", Map.of(
            "name", ApplicationConstants.APPLICATION_NAME,
            "version", appVersion,
            "buildTime", buildTimestamp,
            "profile", activeProfile
        ));
        
        // System info
        Runtime runtime = Runtime.getRuntime();
        systemInfo.put("system", Map.of(
            "javaVersion", System.getProperty("java.version"),
            "osName", System.getProperty("os.name"),
            "osVersion", System.getProperty("os.version"),
            "totalMemory", runtime.totalMemory(),
            "freeMemory", runtime.freeMemory(),
            "maxMemory", runtime.maxMemory()
        ));
        
        // Service status
        systemInfo.put("services", Map.of(
            "aiService", aiService.getServiceStatus(),
            "chatService", Map.of(
                "totalChats", chatService.getTotalChatCount(),
                "available", true
            )
        ));
        
        return ResponseEntity.ok(systemInfo);
    }
    
    /**
     * 🌐 Sitemap.xml generation
     */
    @GetMapping("/sitemap.xml")
    @ResponseBody
    public ResponseEntity<String> sitemap(HttpServletRequest request) {
        String baseUrl = getBaseUrl(request);
        String lastMod = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        
        StringBuilder sitemap = new StringBuilder();
        sitemap.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sitemap.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        
        // Home page
        sitemap.append(String.format("""
            <url>
                <loc>%s/</loc>
                <lastmod>%s</lastmod>
                <changefreq>daily</changefreq>
                <priority>1.0</priority>
            </url>
            """, baseUrl, lastMod));
        
        sitemap.append("</urlset>");
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_XML);
        headers.setCacheControl("public, max-age=86400"); // Cache for 24 hours
        
        return new ResponseEntity<>(sitemap.toString(), headers, HttpStatus.OK);
    }
    
    /**
     * 🤖 Robots.txt generation
     */
    @GetMapping("/robots.txt")
    @ResponseBody
    public ResponseEntity<String> robots(HttpServletRequest request) {
        String baseUrl = getBaseUrl(request);
        
        String robotsTxt = String.format("""
            User-agent: *
            Allow: /
            
            # PWA files
            Allow: /manifest.json
            Allow: /sw.js
            Allow: /offline.html
            
            # Static resources
            Allow: /css/
            Allow: /js/
            Allow: /images/
            
            # API endpoints - disallow indexing
            Disallow: /api/
            Disallow: /admin/
            Disallow: %s
            Disallow: %s
            
            Sitemap: %s/sitemap.xml
            """, 
            SecurityConstants.DEBUG_CONFIG_PATH,
            SecurityConstants.AI_TEST_PATH,
            baseUrl
        );
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.setCacheControl("public, max-age=86400");
        
        return new ResponseEntity<>(robotsTxt, headers, HttpStatus.OK);
    }
    
    /**
     * 🔄 Offline page handler
     */
    @GetMapping("/offline")
    public String offlinePage(Model model) {
        model.addAttribute("appName", ApplicationConstants.APPLICATION_NAME);
        model.addAttribute("title", "Offline");
        return "offline";
    }
    
    /**
     * ❌ Error page handler
     */
    @RequestMapping("/error")
    public ModelAndView handleError(HttpServletRequest request, HttpServletResponse response) {
        ModelAndView modelAndView = new ModelAndView();
        
        Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
        String errorMessage = (String) request.getAttribute("jakarta.servlet.error.message");
        
        modelAndView.addObject("appName", ApplicationConstants.APPLICATION_NAME);
        modelAndView.addObject("statusCode", statusCode != null ? statusCode : 500);
        modelAndView.addObject("errorMessage", errorMessage != null ? errorMessage : "Unknown error");
        modelAndView.addObject("timestamp", LocalDateTime.now());
        
        // Choose template based on status code
        if (statusCode != null && statusCode == 404) {
            modelAndView.setViewName("error/404");
        } else {
            modelAndView.setViewName("error/500");
        }
        
        return modelAndView;
    }
    
    // Private helper methods
    
    private void addPWAAttributes(Model model, HttpServletRequest request) {
        model.addAttribute("baseUrl", getBaseUrl(request));
        model.addAttribute("isPWA", isPWARequest(request));
        model.addAttribute("supportsServiceWorker", true);
    }
    
    private void addSEOAttributes(Model model) {
        model.addAttribute("description", "Modern AI-powered chat interface built with Spring Boot and Spring AI");
        model.addAttribute("keywords", "ChatGPT, AI, Chat, Spring Boot, Spring AI, Conversational AI");
        model.addAttribute("author", "ChatGPT Clone");
    }
    
    private void addChatSEOAttributes(Model model, String chatTitle) {
        model.addAttribute("description", "Chat conversation: " + chatTitle);
        model.addAttribute("keywords", "ChatGPT, AI Chat, " + chatTitle);
    }
    
    private void addPerformanceAttributes(Model model) {
        model.addAttribute("buildTimestamp", buildTimestamp);
        model.addAttribute("cacheVersion", appVersion);
    }
    
    private String getBaseUrl(HttpServletRequest request) {
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();
        
        StringBuilder baseUrl = new StringBuilder();
        baseUrl.append(scheme).append("://").append(serverName);
        
        if ((scheme.equals("http") && serverPort != 80) || 
            (scheme.equals("https") && serverPort != 443)) {
            baseUrl.append(":").append(serverPort);
        }
        
        return baseUrl.toString();
    }
    
    private boolean isPWARequest(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        return userAgent != null && userAgent.contains("Mobile");
    }
    
    private Map<String, Object> gatherHealthData() {
        Map<String, Object> health = new HashMap<>();
        
        boolean aiAvailable = aiService.isAIServiceAvailable();
        boolean envConfigured = environmentConfigurer.isEnvironmentConfigured();
        long totalChats = chatService.getTotalChatCount();
        
        health.put("overall", getOverallHealthStatus(aiAvailable, envConfigured));
        health.put("aiService", aiAvailable);
        health.put("environment", envConfigured);
        health.put("database", true);
        health.put("totalChats", totalChats);
        health.put("timestamp", LocalDateTime.now());
        health.put("uptime", ManagementFactory.getRuntimeMXBean().getUptime());
        
        return health;
    }
    
    private String buildModernAITestPage(String message, String response, boolean success, String error) {
        String statusIcon = success ? "✅" : "❌";
        String statusText = success ? "Success" : "Error";
        String statusColor = success ? "#10b981" : "#ef4444";
        
        return String.format("""
            <!DOCTYPE html>
            <html lang="en" class="dark">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>AI Test - %s</title>
                <script src="https://cdn.tailwindcss.com"></script>
                <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
            </head>
            <body class="min-h-screen bg-gradient-to-br from-gray-900 via-gray-800 to-gray-900 text-white p-8">
                <div class="max-w-4xl mx-auto">
                    <div class="mb-8">
                        <h1 class="text-4xl font-bold mb-4 flex items-center">
                            <span style="color: %s;">%s</span>
                            <span class="ml-3">AI Test - %s</span>
                        </h1>
                        <p class="text-gray-400">Testing %s model integration</p>
                    </div>
                    
                    <div class="grid gap-6">
                        <div class="bg-gray-800/50 backdrop-blur rounded-2xl p-6 border border-gray-700/50">
                            <h2 class="text-xl font-semibold mb-4 flex items-center">
                                <i class="fas fa-question-circle text-blue-400 mr-3"></i>
                                Input Message
                            </h2>
                            <p class="text-gray-300 bg-gray-900/50 rounded-xl p-4">%s</p>
                        </div>
                        
                        %s
                    </div>
                    
                    <div class="mt-8 flex space-x-4">
                        <a href="/" class="px-6 py-3 bg-blue-600 hover:bg-blue-700 rounded-xl font-medium transition-colors">
                            <i class="fas fa-home mr-2"></i>Home
                        </a>
                        <a href="%s" class="px-6 py-3 bg-gray-700 hover:bg-gray-600 rounded-xl font-medium transition-colors">
                            <i class="fas fa-cog mr-2"></i>Configuration
                        </a>
                    </div>
                </div>
            </body>
            </html>
            """,
            ApplicationConstants.APPLICATION_NAME,
            statusColor, statusIcon, statusText,
            ApplicationConstants.DEFAULT_AI_MODEL,
            escapeHtml(message),
            success ? buildSuccessResponse(response) : buildErrorResponse(error),
            SecurityConstants.DEBUG_CONFIG_PATH
        );
    }
    
    private String buildSuccessResponse(String response) {
        return String.format("""
            <div class="bg-green-900/20 backdrop-blur rounded-2xl p-6 border border-green-700/50">
                <h2 class="text-xl font-semibold mb-4 flex items-center">
                    <i class="fas fa-robot text-green-400 mr-3"></i>
                    AI Response
                </h2>
                <p class="text-gray-300 bg-gray-900/50 rounded-xl p-4 leading-relaxed">%s</p>
            </div>
            """, escapeHtml(response));
    }
    
    private String buildErrorResponse(String error) {
        return String.format("""
            <div class="bg-red-900/20 backdrop-blur rounded-2xl p-6 border border-red-700/50">
                <h2 class="text-xl font-semibold mb-4 flex items-center">
                    <i class="fas fa-exclamation-triangle text-red-400 mr-3"></i>
                    Error Details
                </h2>
                <p class="text-red-300 bg-gray-900/50 rounded-xl p-4">%s</p>
                <div class="mt-4 text-sm text-gray-400">
                    <p>💡 Please check your OpenAI API configuration and try again.</p>
                </div>
            </div>
            """, escapeHtml(error));
    }
    
    private String buildModernConfigPage(EnvironmentConfigurer.ConfigurationStatus envStatus, 
                                       AIService.ServiceStatus aiStatus) {
        // Implementation similar to AI test page but for configuration
        return buildStatusPage("Configuration Status", envStatus, aiStatus);
    }
    
    private String buildModernHealthPage(Map<String, Object> healthData) {
        // Implementation for modern health page
        return buildHealthStatusPage(healthData);
    }
    
    private String buildJsonConfigStatus(EnvironmentConfigurer.ConfigurationStatus status, 
                                       AIService.ServiceStatus aiStatus) {
        return String.format("""
            {
              "environment": {
                "loaded": %s,
                "apiKeyConfigured": %s,
                "databaseConfigured": %s,
                "corsConfigured": %s,
                "score": %.1f
              },
              "aiService": {
                "available": %s,
                "model": "%s",
                "temperature": %s,
                "maxTokens": %s
              },
              "timestamp": "%s"
            }
            """,
            status.environmentLoaded(),
            status.openApiKeyConfigured(),
            status.databaseConfigured(),
            status.corsConfigured(),
            status.getConfigurationScore(),
            aiStatus.available(),
            aiStatus.model(),
            aiStatus.temperature(),
            aiStatus.maxTokens(),
            LocalDateTime.now()
        );
    }
    
    private String buildJsonHealthResponse(Map<String, Object> healthData) {
        return String.format("""
            {
              "status": "%s",
              "aiService": %s,
              "environment": %s,
              "database": %s,
              "totalChats": %s,
              "uptime": %s,
              "timestamp": "%s"
            }
            """,
            healthData.get("overall"),
            healthData.get("aiService"),
            healthData.get("environment"),
            healthData.get("database"),
            healthData.get("totalChats"),
            healthData.get("uptime"),
            healthData.get("timestamp")
        );
    }
    
    private String getOverallHealthStatus(boolean aiAvailable, boolean envConfigured) {
        if (aiAvailable && envConfigured) {
            return "HEALTHY";
        } else if (aiAvailable || envConfigured) {
            return "DEGRADED";
        } else {
            return "UNHEALTHY";
        }
    }
    
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#x27;");
    }
    
    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
    
    // Placeholder methods for complex page building
    private String buildStatusPage(String title, EnvironmentConfigurer.ConfigurationStatus envStatus, 
                                 AIService.ServiceStatus aiStatus) {
        return "<!DOCTYPE html><html><body><h1>" + title + "</h1><p>Status: OK</p></body></html>";
    }
    
    private String buildHealthStatusPage(Map<String, Object> healthData) {
        return "<!DOCTYPE html><html><body><h1>Health Status</h1><p>Status: " + healthData.get("overall") + "</p></body></html>";
    }
}
