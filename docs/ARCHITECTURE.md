# Spring AI és Frontend-Backend Kapcsolatok Részletes Útmutató

## 📋 Tartalomjegyzék

1. [Spring AI Működési Elv](#spring-ai-működési-elv)
2. [Frontend-Backend Adatfolyam](#frontend-backend-adatfolyam)
3. [Komponensek Közötti Kapcsolatok](#komponensek-közötti-kapcsolatok)
4. [Konfigurációs Rendszer Működése](#konfigurációs-rendszer-működése)
5. [Hibakezelési Mechanizmusok](#hibakezelési-mechanizmusok)
6. [Teljesítmény és Optimalizáció](#teljesítmény-és-optimalizáció)

---

## Spring AI Működési Elv

### 🧠 Mi a Spring AI?

A **Spring AI** egy új projekt a Spring portfolióban, amely egyszerűsíti az AI szolgáltatások integrációját Spring alkalmazásokba. Ez az absztrakciós réteg lehetővé teszi különböző AI szolgáltatók (OpenAI, Azure OpenAI, Hugging Face, stb.) egységes használatát.

### 🔧 Alapvető Komponensek

#### 1. ChatClient - AI Kommunikáció Központja

```java
@Service
public class AIService {
    private final ChatClient chatClient;
    private final InMemoryChatMemory chatMemory;
    
    public AIService(ChatClient.Builder chatClientBuilder) {
        // Memory system inicializálása beszélgetések tárolásához
        this.chatMemory = new InMemoryChatMemory();
        
        // ChatClient építése memory advisor-ral
        this.chatClient = chatClientBuilder
                .defaultAdvisors(new MessageChatMemoryAdvisor(chatMemory))
                .build();
    }
}
```

**Magyarázat:**
- **ChatClient:** A Spring AI fő interfaceje az AI modellekkel való kommunikációhoz
- **InMemoryChatMemory:** Memóriában tárolja a beszélgetés történetét
- **MessageChatMemoryAdvisor:** Automatikusan hozzáadja a korábbi üzeneteket a kontextushoz

#### 2. AI Request/Response Ciklus

```java
public String generateResponse(String userMessage) {
    logger.debug("Generating AI response for message length: {}", 
                userMessage != null ? userMessage.length() : 0);
    
    try {
        // 1. Validálás
        validateUserMessage(userMessage);
        
        // 2. AI kérés végrehajtása
        String response = chatClient.prompt()
                .user(userMessage)           // Felhasználói üzenet hozzáadása
                .call()                      // API hívás végrehajtása
                .content();                  // Válasz tartalmának kinyerése
        
        // 3. Logolás és visszatérés
        logSuccessfulResponse(response);
        return response;
        
    } catch (Exception e) {
        logger.error("❌ Error generating AI response", e);
        throw AIServiceException.responseGenerationError(e.getMessage());
    }
}
```

**Folyamat lépései:**
1. **Validálás:** Bemeneti üzenet ellenőrzése (nem üres, nem túl hosszú)
2. **Prompt Building:** Prompt összeállítása user üzenettel
3. **API Call:** OpenAI API hívás végrehajtása
4. **Response Processing:** Válasz feldolgozása és visszaadása
5. **Error Handling:** Hibák kezelése és logolása

#### 3. Kontextusos Beszélgetések

```java
public String generateResponseWithContext(String userMessage, String conversationId) {
    try {
        // Kontextusos kérés conversation ID-val
        String response = chatClient.prompt()
                .user(userMessage)
                .advisors(a -> a.param("conversation_id", conversationId))
                .call()
                .content();
        
        return response;
        
    } catch (Exception e) {
        // Fallback: sima válasz kontextus nélkül
        logger.info("Falling back to simple response without context");
        return generateResponse(userMessage);
    }
}
```

### 🔄 Spring AI Configuration Flow

```
1. application.properties
   ┌─────────────────────────────────┐
   │ spring.ai.openai.api-key=...    │
   │ spring.ai.openai.chat.options.  │
   │   model=gpt-3.5-turbo          │
   │   temperature=0.7              │
   │   max-tokens=1000              │
   └─────────────────────────────────┘
              ↓
2. Auto-Configuration
   ┌─────────────────────────────────┐
   │ OpenAiAutoConfiguration         │
   │ ├─ OpenAiApi Bean               │
   │ ├─ ChatClient.Builder Bean      │
   │ └─ Default ChatModel            │
   └─────────────────────────────────┘
              ↓
3. AIService Initialization
   ┌─────────────────────────────────┐
   │ ChatClient chatClient           │
   │ InMemoryChatMemory memory       │
   │ MessageChatMemoryAdvisor        │
   └─────────────────────────────────┘
```

---

## Frontend-Backend Adatfolyam

### 🌐 Teljes Request-Response Ciklus

#### 1. Felhasználói Interakció → Backend API

```javascript
// frontend/js/chat.js
async function sendMessage() {
    const messageInput = document.getElementById('messageInput');
    const message = messageInput.value.trim();
    
    // 1. Felhasználói üzenet megjelenítése azonnal
    displayMessage(message, 'user');
    messageInput.value = '';
    
    // 2. Loading state megjelenítése
    showTypingIndicator();
    
    try {
        // 3. API hívás a backend-hez
        const response = await fetch(`/api/chats/${chatId}/messages`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify({
                content: message
            })
        });
        
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        }
        
        // 4. AI válasz feldolgozása
        const aiMessage = await response.json();
        hideTypingIndicator();
        displayMessage(aiMessage.content, 'assistant');
        
    } catch (error) {
        hideTypingIndicator();
        showErrorMessage('Failed to send message. Please try again.');
    }
}
```

#### 2. Backend Feldolgozás

```java
// ChatController.java
@PostMapping("/{id}/messages")
public ResponseEntity<MessageResponse> sendMessage(
        @PathVariable Long id, 
        @Valid @RequestBody CreateMessageRequest request) {
    
    logger.debug("Sending message to chat ID: {}", id);
    
    try {
        // 1. Felhasználói üzenet mentése
        CreateMessageRequest userMessageRequest = 
            CreateMessageRequest.userMessage(id, request.content());
        Message userMessage = messageService.createMessage(userMessageRequest);
        
        // 2. AI válasz generálása
        String aiResponse = aiService.generateResponse(request.content());
        
        // 3. AI válasz mentése
        CreateMessageRequest assistantMessageRequest = 
            CreateMessageRequest.assistantMessage(id, aiResponse);
        Message assistantMessage = messageService.createMessage(assistantMessageRequest);
        
        // 4. Válasz visszaküldése
        MessageResponse response = MessageResponse.from(assistantMessage);
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        logger.error("Error while processing message", e);
        throw new AIServiceException("Failed to process message", e);
    }
}
```

#### 3. Adatfolyam Diagram

```
Frontend                 Backend                    OpenAI API
   │                        │                          │
   ├─ User types message    │                          │
   ├─ POST /api/chats/1/messages                       │
   │  { "content": "Hello" }│                          │
   │                        ├─ Validate request        │
   │                        ├─ Save user message       │
   │                        ├─ Call AIService          │
   │                        │                          │
   │                        ├─ POST https://api.openai.com/v1/chat/completions
   │                        │  {                       │
   │                        │    "model": "gpt-3.5-turbo",
   │                        │    "messages": [         │
   │                        │      {"role": "user",    │
   │                        │       "content": "Hello"}│
   │                        │    ]                     │
   │                        │  }                       │
   │                        │                          ├─ Process request
   │                        │                          ├─ Generate response
   │                        │                          │
   │                        │  ◄─────────────────────  │
   │                        │  {                       │
   │                        │    "choices": [{         │
   │                        │      "message": {        │
   │                        │        "content": "Hi!"  │
   │                        │      }                   │
   │                        │    }]                    │
   │                        │  }                       │
   │                        │                          │
   │                        ├─ Save AI response        │
   │                        ├─ Return MessageResponse  │
   │  ◄─────────────────────┤                          │
   │  {                     │                          │
   │    "id": 2,            │                          │
   │    "type": "ASSISTANT",│                          │
   │    "content": "Hi!",   │                          │
   │    "createdAt": "..."  │                          │
   │  }                     │                          │
   │                        │                          │
   ├─ Display AI message    │                          │
   ├─ Update UI             │                          │
```

### 🔄 Real-time UI Updates

#### Message Display System

```javascript
// chat.js - UI update functions
function displayMessage(content, type) {
    const messagesContainer = document.getElementById('messagesContainer');
    
    const messageElement = document.createElement('div');
    messageElement.className = `message ${type}-message animate-fade-in`;
    
    if (type === 'user') {
        messageElement.innerHTML = `
            <div class="message-content user-content">
                <div class="message-text">${escapeHtml(content)}</div>
                <div class="message-time">${formatTime(new Date())}</div>
            </div>
            <div class="message-avatar user-avatar">
                <i class="fas fa-user"></i>
            </div>
        `;
    } else {
        messageElement.innerHTML = `
            <div class="message-avatar ai-avatar">
                <i class="fas fa-robot"></i>
            </div>
            <div class="message-content ai-content">
                <div class="message-text">${escapeHtml(content)}</div>
                <div class="message-time">${formatTime(new Date())}</div>
            </div>
        `;
    }
    
    messagesContainer.appendChild(messageElement);
    scrollToBottom();
}

function showTypingIndicator() {
    const indicator = document.createElement('div');
    indicator.id = 'typingIndicator';
    indicator.className = 'message assistant-message typing-indicator';
    indicator.innerHTML = `
        <div class="message-avatar ai-avatar">
            <i class="fas fa-robot"></i>
        </div>
        <div class="message-content">
            <div class="typing-dots">
                <span></span><span></span><span></span>
            </div>
        </div>
    `;
    
    document.getElementById('messagesContainer').appendChild(indicator);
    scrollToBottom();
}
```

---

## Komponensek Közötti Kapcsolatok

### 🏗️ Architektúrális Rétegek

```
┌─────────────────────────────────────────────────────────────┐
│                    Frontend Layer                           │
├─────────────────────────────────────────────────────────────┤
│  HTML Templates (Thymeleaf)  │  JavaScript (Vanilla JS)     │
│  ├─ index.html               │  ├─ app.js                   │
│  ├─ chat.html                │  ├─ chat.js                  │
│  └─ layout/base.html         │  └─ utils.js                 │
├─────────────────────────────────────────────────────────────┤
│                 Controller Layer                            │
├─────────────────────────────────────────────────────────────┤
│  WebController               │  ChatController (REST API)   │
│  ├─ GET /                    │  ├─ GET /api/chats            │
│  ├─ GET /chat/{id}           │  ├─ POST /api/chats           │
│  └─ GET /manifest.json       │  ├─ POST /api/chats/{id}/msg  │
├─────────────────────────────────────────────────────────────┤
│                  Service Layer                              │
├─────────────────────────────────────────────────────────────┤
│  ChatService                 │  MessageService  │  AIService │
│  ├─ createChat()             │  ├─ createMsg()  │  ├─ generate│
│  ├─ getAllChats()            │  ├─ getByChat()  │  ├─ health  │
│  └─ deleteChat()             │  └─ validate()   │  └─ memory  │
├─────────────────────────────────────────────────────────────┤
│                Repository Layer                             │
├─────────────────────────────────────────────────────────────┤
│  ChatRepository              │  MessageRepository            │
│  ├─ JPA Queries              │  ├─ JPA Queries               │
│  ├─ Custom Methods           │  ├─ Custom Methods            │
│  └─ Pagination               │  └─ Sorting                   │
├─────────────────────────────────────────────────────────────┤
│                  Entity Layer                               │
├─────────────────────────────────────────────────────────────┤
│  Chat Entity                 │  Message Entity               │
│  ├─ @OneToMany Messages      │  ├─ @ManyToOne Chat           │
│  ├─ Timestamps               │  ├─ MessageType Enum          │
│  └─ Validation               │  └─ Content (TEXT)            │
├─────────────────────────────────────────────────────────────┤
│                 Database Layer                              │
├─────────────────────────────────────────────────────────────┤
│  H2 (Development)            │  PostgreSQL (Production)     │
└─────────────────────────────────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                 External Services                           │
├─────────────────────────────────────────────────────────────┤
│                    OpenAI API                               │
│  ├─ ChatGPT-3.5-turbo                                       │
│  ├─ ChatGPT-4                                               │
│  └─ Custom Models                                           │
└─────────────────────────────────────────────────────────────┘
```

### 🔗 Komponens Interakciók

#### 1. Chat Létrehozási Flow

```
User Click "New Chat" (Frontend)
              ↓
JavaScript: createNewChat()
              ↓
POST /api/chats { "title": "New conversation" }
              ↓
ChatController.createChat()
              ↓
ChatService.createChat()
              ↓
ChatRepository.save()
              ↓
Database: INSERT INTO chats
              ↓
Response: ChatResponse DTO
              ↓
Frontend: Redirect to /chat/{id}
```

#### 2. Üzenet Küldési Flow

```
User Types Message (Frontend)
              ↓
JavaScript: sendMessage()
              ↓
POST /api/chats/{id}/messages { "content": "Hello" }
              ↓
ChatController.sendMessage()
              ↓
MessageService.createMessage() [USER message]
              ↓
Database: INSERT INTO messages (type=USER)
              ↓
AIService.generateResponse()
              ↓
Spring AI ChatClient
              ↓
OpenAI API Call
              ↓
AI Response Received
              ↓
MessageService.createMessage() [ASSISTANT message]
              ↓
Database: INSERT INTO messages (type=ASSISTANT)
              ↓
Response: MessageResponse DTO
              ↓
Frontend: Display AI Message
```

### 🎯 Data Transfer Objects (DTOs)

#### Chat DTOs

```java
// Request DTOs
public record CreateChatRequest(
    @NotBlank(message = "Title cannot be empty")
    @Size(max = 255, message = "Title too long")
    String title
) {
    public static CreateChatRequest withTitle(String title) {
        return new CreateChatRequest(title);
    }
}

public record UpdateChatRequest(
    @NotBlank
    @Size(max = 255)
    String title
) {}

// Response DTO
public record ChatResponse(
    Long id,
    String title,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    int messageCount
) {
    public static ChatResponse from(Chat chat) {
        return new ChatResponse(
            chat.getId(),
            chat.getTitle(),
            chat.getCreatedAt(),
            chat.getUpdatedAt(),
            chat.getMessages() != null ? chat.getMessages().size() : 0
        );
    }
}
```

#### Message DTOs

```java
// Request DTO
public record CreateMessageRequest(
    @NotNull Long chatId,
    @NotBlank @Size(max = 10000) String content,
    MessageType type
) {
    // Factory methods
    public static CreateMessageRequest userMessage(Long chatId, String content) {
        return new CreateMessageRequest(chatId, content, MessageType.USER);
    }
    
    public static CreateMessageRequest assistantMessage(Long chatId, String content) {
        return new CreateMessageRequest(chatId, content, MessageType.ASSISTANT);
    }
}

// Response DTO
public record MessageResponse(
    Long id,
    MessageType type,
    String content,
    LocalDateTime createdAt,
    Long chatId
) {
    public static MessageResponse from(Message message) {
        return new MessageResponse(
            message.getId(),
            message.getType(),
            message.getContent(),
            message.getCreatedAt(),
            message.getChat().getId()
        );
    }
}
```

---

## Konfigurációs Rendszer Működése

### 🔧 Environment Configuration Flow

#### 1. EnvironmentConfigurer Component

```java
@Component
public class EnvironmentConfigurer {
    
    @PostConstruct
    public void configureEnvironment() {
        logger.info("🔧 Configuring application environment...");
        
        // 1. .env fájl betöltése
        loadDotEnvFile();
        
        // 2. Környezeti változók validálása
        validateEnvironmentVariables();
        
        // 3. Konfigurációs státusz létrehozása
        createConfigurationStatus();
        
        logger.info("✅ Environment configuration completed!");
    }
    
    private void loadDotEnvFile() {
        try {
            // Dotenv library használata
            Dotenv dotenv = Dotenv.configure()
                    .directory(".")
                    .filename(".env")
                    .ignoreIfMissing()
                    .load();
            
            // Környezeti változók beállítása
            dotenv.entries().forEach(entry -> 
                System.setProperty(entry.getKey(), entry.getValue())
            );
            
        } catch (Exception e) {
            logger.warn("⚠️ Could not load .env file: {}", e.getMessage());
        }
    }
}
```

#### 2. Configuration Validation

```java
public record ConfigurationStatus(
    boolean environmentLoaded,
    boolean openApiKeyConfigured,
    boolean databaseConfigured,
    boolean corsConfigured
) {
    public double getConfigurationScore() {
        int score = 0;
        if (environmentLoaded) score += 25;
        if (openApiKeyConfigured) score += 35;
        if (databaseConfigured) score += 25;
        if (corsConfigured) score += 15;
        return score;
    }
    
    public boolean isFullyConfigured() {
        return getConfigurationScore() == 100.0;
    }
}
```

#### 3. Profile-based Configuration

```properties
# application.properties (default)
spring.profiles.active=dev
app.environment=development

# application-dev.properties
spring.datasource.url=jdbc:h2:mem:chatgpt_clone
spring.jpa.hibernate.ddl-auto=create-drop
logging.level.com.ai.springboot=DEBUG

# application-prod.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/chatgpt_clone
spring.jpa.hibernate.ddl-auto=validate
logging.level.com.ai.springboot=INFO

# application-test.properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop
```

### 🎚️ Configuration Precedence

```
1. Command Line Arguments
   --spring.ai.openai.api-key=sk-xxx
              ↓
2. System Properties
   -Dspring.ai.openai.api-key=sk-xxx
              ↓
3. Environment Variables
   OPENAI_API_KEY=sk-xxx
              ↓
4. .env File
   OPENAI_API_KEY=sk-xxx
              ↓
5. application-{profile}.properties
   spring.ai.openai.api-key=${OPENAI_API_KEY}
              ↓
6. application.properties
   spring.ai.openai.api-key=${OPENAI_API_KEY:default-key}
```

---

## Hibakezelési Mechanizmusok

### 🚨 Globális Exception Handling

#### GlobalExceptionHandler

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    @ExceptionHandler(ChatNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleChatNotFound(ChatNotFoundException ex) {
        logger.warn("Chat not found: {}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.builder()
                .error("CHAT_NOT_FOUND")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
                
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    @ExceptionHandler(AIServiceException.class)
    public ResponseEntity<ErrorResponse> handleAIService(AIServiceException ex) {
        logger.error("AI Service error: {}", ex.getMessage(), ex);
        
        ErrorResponse error = ErrorResponse.builder()
                .error("AI_SERVICE_ERROR")
                .message("Failed to generate AI response")
                .details(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
                
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }
    
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(ValidationException ex) {
        logger.warn("Validation error: {}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.builder()
                .error("VALIDATION_ERROR")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
                
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
```

#### Frontend Error Handling

```javascript
// Enhanced error handling with retry mechanism
class ErrorHandler {
    static async handleApiError(error, context = '') {
        console.error(`API Error in ${context}:`, error);
        
        if (error.status === 404) {
            NotificationManager.show('Resource not found', 'error');
            return { retry: false };
        }
        
        if (error.status === 503) {
            NotificationManager.show('AI service temporarily unavailable', 'warning');
            return { retry: true, delay: 3000 };
        }
        
        if (error.status >= 500) {
            NotificationManager.show('Server error occurred', 'error');
            return { retry: true, delay: 5000 };
        }
        
        // Client errors (4xx)
        NotificationManager.show('Request failed. Please check your input.', 'error');
        return { retry: false };
    }
    
    static async withRetry(apiCall, maxRetries = 3, context = '') {
        let lastError;
        
        for (let attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                return await apiCall();
            } catch (error) {
                lastError = error;
                console.warn(`Attempt ${attempt}/${maxRetries} failed:`, error);
                
                const errorInfo = await this.handleApiError(error, context);
                
                if (!errorInfo.retry || attempt === maxRetries) {
                    break;
                }
                
                // Wait before retry
                await new Promise(resolve => setTimeout(resolve, errorInfo.delay || 1000));
            }
        }
        
        throw lastError;
    }
}

// Usage example
async function sendMessage(chatId, message) {
    return await ErrorHandler.withRetry(async () => {
        const response = await fetch(`/api/chats/${chatId}/messages`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ content: message })
        });
        
        if (!response.ok) {
            const error = new Error(`HTTP ${response.status}`);
            error.status = response.status;
            throw error;
        }
        
        return await response.json();
    }, 3, 'sendMessage');
}
```

### 🔍 Monitoring és Health Checks

#### Health Check Endpoints

```java
@RestController
public class HealthController {
    
    private final AIService aiService;
    private final ChatService chatService;
    private final EnvironmentConfigurer environmentConfigurer;
    
    @GetMapping("/health/detailed")
    public ResponseEntity<Map<String, Object>> detailedHealth() {
        Map<String, Object> health = new HashMap<>();
        
        boolean aiAvailable = aiService.isAIServiceAvailable();
        boolean envConfigured = environmentConfigurer.isEnvironmentConfigured();
        long totalChats = chatService.getTotalChatCount();
        
        health.put("status", determineOverallStatus(aiAvailable, envConfigured));
        health.put("components", Map.of(
            "aiService", Map.of("status", aiAvailable ? "UP" : "DOWN"),
            "database", Map.of("status", "UP", "totalChats", totalChats),
            "environment", Map.of("status", envConfigured ? "UP" : "DOWN")
        ));
        health.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(health);
    }
    
    @GetMapping("/health/ai")
    public ResponseEntity<Map<String, Object>> aiHealth() {
        try {
            String testResponse = aiService.generateResponse("Health check");
            
            return ResponseEntity.ok(Map.of(
                "status", "UP",
                "model", "gpt-3.5-turbo",
                "testResponse", testResponse.substring(0, Math.min(50, testResponse.length())),
                "timestamp", LocalDateTime.now()
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(503).body(Map.of(
                "status", "DOWN",
                "error", e.getMessage(),
                "timestamp", LocalDateTime.now()
            ));
        }
    }
}
```

---

## Teljesítmény és Optimalizáció

### ⚡ Frontend Optimalizáció

#### 1. Aszinkron Betöltés és Lazy Loading

```javascript
// Progressive loading of chat messages
class MessageLoader {
    constructor(chatId) {
        this.chatId = chatId;
        this.page = 0;
        this.loading = false;
        this.hasMore = true;
    }
    
    async loadMessages(append = false) {
        if (this.loading || !this.hasMore) return;
        
        this.loading = true;
        showLoadingIndicator();
        
        try {
            const response = await fetch(
                `/api/chats/${this.chatId}/messages?page=${this.page}&size=20`
            );
            
            const messages = await response.json();
            
            if (messages.length === 0) {
                this.hasMore = false;
            } else {
                if (append) {
                    appendMessages(messages);
                } else {
                    displayMessages(messages);
                }
                this.page++;
            }
            
        } catch (error) {
            console.error('Failed to load messages:', error);
        } finally {
            this.loading = false;
            hideLoadingIndicator();
        }
    }
    
    // Infinite scroll implementation
    setupInfiniteScroll() {
        const container = document.getElementById('messagesContainer');
        
        container.addEventListener('scroll', () => {
            if (container.scrollTop === 0 && this.hasMore) {
                this.loadMessages(true);
            }
        });
    }
}
```

#### 2. Optimalizált DOM Manipuláció

```javascript
// Virtual scrolling for large message lists
class VirtualMessageList {
    constructor(container, itemHeight = 100) {
        this.container = container;
        this.itemHeight = itemHeight;
        this.visibleStart = 0;
        this.visibleEnd = 0;
        this.messages = [];
        
        this.setupScrollListener();
    }
    
    updateMessages(messages) {
        this.messages = messages;
        this.updateVisibleItems();
    }
    
    updateVisibleItems() {
        const containerHeight = this.container.clientHeight;
        const scrollTop = this.container.scrollTop;
        
        this.visibleStart = Math.floor(scrollTop / this.itemHeight);
        this.visibleEnd = Math.min(
            this.visibleStart + Math.ceil(containerHeight / this.itemHeight) + 1,
            this.messages.length
        );
        
        this.renderVisibleItems();
    }
    
    renderVisibleItems() {
        // Only render visible messages for performance
        const fragment = document.createDocumentFragment();
        
        for (let i = this.visibleStart; i < this.visibleEnd; i++) {
            const message = this.messages[i];
            const element = this.createMessageElement(message, i);
            fragment.appendChild(element);
        }
        
        this.container.innerHTML = '';
        this.container.appendChild(fragment);
    }
}
```

### 🚀 Backend Optimalizáció

#### 1. Database Query Optimization

```java
@Repository
public interface ChatRepository extends JpaRepository<Chat, Long> {
    
    // Optimalized query with pagination
    @Query("""
        SELECT c FROM Chat c 
        LEFT JOIN FETCH c.messages m 
        WHERE c.id = :chatId 
        ORDER BY m.createdAt ASC
        """)
    Optional<Chat> findByIdWithMessages(@Param("chatId") Long chatId);
    
    // Batch loading with size limit
    @Query("""
        SELECT c FROM Chat c 
        WHERE c.id IN :ids 
        ORDER BY c.updatedAt DESC
        """)
    List<Chat> findAllByIds(@Param("ids") List<Long> ids);
    
    // Count query optimization
    @Query("SELECT COUNT(c) FROM Chat c WHERE c.createdAt >= :since")
    long countChatsCreatedSince(@Param("since") LocalDateTime since);
}
```

#### 2. Caching Strategy

```java
@Service
@CacheConfig(cacheNames = "chats")
public class ChatService {
    
    @Cacheable(key = "#id", unless = "#result == null")
    public Optional<Chat> findChatById(Long id) {
        return chatRepository.findById(id);
    }
    
    @Cacheable(key = "'all-chats'", unless = "#result.size() == 0")
    public List<Chat> getAllChats() {
        return chatRepository.findAllOrderByCreatedAtDesc();
    }
    
    @CacheEvict(key = "#chat.id")
    public Chat updateChat(Chat chat) {
        return chatRepository.save(chat);
    }
    
    @CacheEvict(allEntries = true)
    public void deleteChat(Long chatId) {
        chatRepository.deleteById(chatId);
    }
}
```

#### 3. AI Service Optimization

```java
@Service
public class AIService {
    
    // Connection pooling for AI API calls
    private final RestTemplate restTemplate;
    
    @Async("aiTaskExecutor")
    public CompletableFuture<String> generateResponseAsync(String message) {
        return CompletableFuture.completedFuture(
            generateResponse(message)
        );
    }
    
    // Request batching for multiple messages
    public List<String> generateBatchResponses(List<String> messages) {
        return messages.parallelStream()
                .map(this::generateResponse)
                .collect(Collectors.toList());
    }
    
    // Response caching for similar queries
    @Cacheable(value = "ai-responses", key = "#message.hashCode()")
    public String generateResponseWithCache(String message) {
        return generateResponse(message);
    }
}
```

---

Ez a részletes útmutató megmagyarázza, hogyan működik együtt a Spring Boot backend és a frontend, valamint hogyan integrálódik a Spring AI a teljes rendszerbe. A dokumentáció segít megérteni az adatfolyamokat, komponensek közötti kapcsolatokat és az optimalizációs lehetőségeket.