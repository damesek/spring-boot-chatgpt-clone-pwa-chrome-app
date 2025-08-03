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
import java.lang.management.ManagementFactory;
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
              "icons": [
                {
                  "src": "data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTkyIiBoZWlnaHQ9IjE5MiIgdmlld0JveD0iMCAwIDE5MiAxOTIiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSIxOTIiIGhlaWdodD0iMTkyIiByeD0iNDgiIGZpbGw9IiMzYjgyZjYiLz4KPHN2ZyB4PSI0OCIgeT0iNDgiIHdpZHRoPSI5NiIgaGVpZ2h0PSI5NiIgdmlld0JveD0iMCAwIDI0IDI0IiBmaWxsPSJub25lIiB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciPgo8cGF0aCBkPSJNMTIgMkM2LjQ4IDIgMiA2LjQ4IDIgMTJzNC40OCAxMCAxMCAxMCAxMC00LjQ4IDEwLTEwUzE3LjUyIDIgMTIgMnptLTIgMTVsLTUtNSAxLjQxLTEuNDFMMTAgMTQuMTdsNy41OS03LjU5TDE5IDhsLTkgOXoiIGZpbGw9IndoaXRlIi8+Cjwvc3ZnPgo8L3N2Zz4K",
                  "sizes": "192x192",
                  "type": "image/svg+xml"
                },
                {
                  "src": "data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNTEyIiBoZWlnaHQ9IjUxMiIgdmlld0JveD0iMCAwIDUxMiA1MTIiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSI1MTIiIGhlaWdodD0iNTEyIiByeD0iMTI4IiBmaWxsPSIjM2I4MmY2Ii8+CjxzdmcgeD0iMTI4IiB5PSIxMjgiIHdpZHRoPSIyNTYiIGhlaWdodD0iMjU2IiB2aWV3Qm94PSIwIDAgMjQgMjQiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxwYXRoIGQ9Ik0xMiAyQzYuNDggMiAyIDYuNDggMiAxMnM0LjQ4IDEwIDEwIDEwIDEwLTQuNDggMTAtMTBTMTcuNTIgMiAxMiAyem0tMiAxNWwtNS01IDEuNDEtMS40MUwxMCAxNC4xN2w3LjU5LTcuNTlMMTkgOGwtOSA5eiIgZmlsbD0id2hpdGUiLz4KPC9zdmc+Cjwvc3ZnPgo=",
                  "sizes": "512x512", 
                  "type": "image/svg+xml",
                  "purpose": "any maskable"
                }
              ]
            }
            """, 
            ApplicationConstants.APPLICATION_NAME,
            chatCount,
            appVersion
        );
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setCacheControl("public, max-age=3600"); // Cache for 1 hour
        
        return new ResponseEntity<>(manifestJson, headers, HttpStatus.OK);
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
        return String.format("""
            <!DOCTYPE html>
            <html lang="en" class="dark">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Configuration - %s</title>
                <script src="https://cdn.tailwindcss.com"></script>
                <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
            </head>
            <body class="min-h-screen bg-gradient-to-br from-gray-900 via-gray-800 to-gray-900 text-white p-8">
                <div class="max-w-4xl mx-auto">
                    <h1 class="text-4xl font-bold mb-8">🔧 Configuration Status</h1>
                    
                    <div class="grid gap-6">
                        <div class="bg-gray-800/50 backdrop-blur rounded-2xl p-6 border border-gray-700/50">
                            <h2 class="text-xl font-semibold mb-4">Environment Configuration</h2>
                            <div class="space-y-2">
                                <p><strong>Environment Loaded:</strong> %s</p>
                                <p><strong>OpenAI API Key:</strong> %s</p>
                                <p><strong>Database:</strong> %s</p>
                                <p><strong>CORS:</strong> %s</p>
                                <p><strong>Configuration Score:</strong> %.1f%%</p>
                            </div>
                        </div>
                        
                        <div class="bg-gray-800/50 backdrop-blur rounded-2xl p-6 border border-gray-700/50">
                            <h2 class="text-xl font-semibold mb-4">AI Service Status</h2>
                            <div class="space-y-2">
                                <p><strong>Service Available:</strong> %s</p>
                                <p><strong>Model:</strong> %s</p>
                                <p><strong>Temperature:</strong> %s</p>
                                <p><strong>Max Tokens:</strong> %s</p>
                            </div>
                        </div>
                    </div>
                    
                    <div class="mt-8 flex space-x-4">
                        <a href="/" class="px-6 py-3 bg-blue-600 hover:bg-blue-700 rounded-xl font-medium transition-colors">
                            <i class="fas fa-home mr-2"></i>Home
                        </a>
                        <a href="%s" class="px-6 py-3 bg-gray-700 hover:bg-gray-600 rounded-xl font-medium transition-colors">
                            <i class="fas fa-flask mr-2"></i>AI Test
                        </a>
                    </div>
                </div>
            </body>
            </html>
            """,
            ApplicationConstants.APPLICATION_NAME,
            getStatusIcon(envStatus.environmentLoaded()),
            getStatusIcon(envStatus.openApiKeyConfigured()),
            getStatusIcon(envStatus.databaseConfigured()),
            getStatusIcon(envStatus.corsConfigured()),
            envStatus.getConfigurationScore(),
            getStatusIcon(aiStatus.available()),
            aiStatus.model(),
            aiStatus.temperature(),
            aiStatus.maxTokens(),
            SecurityConstants.AI_TEST_PATH
        );
    }
    
    private String buildModernHealthPage(Map<String, Object> healthData) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="en" class="dark">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Health Check - %s</title>
                <script src="https://cdn.tailwindcss.com"></script>
                <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
            </head>
            <body class="min-h-screen bg-gradient-to-br from-gray-900 via-gray-800 to-gray-900 text-white p-8">
                <div class="max-w-4xl mx-auto">
                    <h1 class="text-4xl font-bold mb-8">🏥 Health Check</h1>
                    
                    <div class="bg-gray-800/50 backdrop-blur rounded-2xl p-6 border border-gray-700/50">
                        <div class="space-y-3">
                            <p><strong>Overall Status:</strong> %s</p>
                            <p><strong>AI Service:</strong> %s</p>
                            <p><strong>Environment:</strong> %s</p>
                            <p><strong>Database:</strong> %s</p>
                            <p><strong>Total Chats:</strong> %s</p>
                            <p><strong>Uptime:</strong> %s ms</p>
                            <p><strong>Timestamp:</strong> %s</p>
                        </div>
                    </div>
                    
                    <div class="mt-8">
                        <a href="/" class="px-6 py-3 bg-blue-600 hover:bg-blue-700 rounded-xl font-medium transition-colors">
                            <i class="fas fa-home mr-2"></i>Home
                        </a>
                    </div>
                </div>
            </body>
            </html>
            """,
            ApplicationConstants.APPLICATION_NAME,
            healthData.get("overall"),
            getStatusIcon((Boolean) healthData.get("aiService")),
            getStatusIcon((Boolean) healthData.get("environment")),
            getStatusIcon((Boolean) healthData.get("database")),
            healthData.get("totalChats"),
            healthData.get("uptime"),
            healthData.get("timestamp")
        );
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
    
    private String getStatusIcon(boolean status) {
        return status ? "✅ OK" : "❌ NOT OK";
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
}
