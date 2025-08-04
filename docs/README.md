55# ChatGPT Clone - Spring Boot & Spring AI Dokumentáció

## 📋 Tartalomjegyzék

1. [Projekt Áttekintés](#projekt-áttekintés)
2. [Architektúra](#architektúra)
3. [Spring Boot Alapok](#spring-boot-alapok)
4. [Spring AI Integráció](#spring-ai-integráció)
5. [Backend Komponensek](#backend-komponensek)
6. [Frontend Kapcsolatok](#frontend-kapcsolatok)
7. [Adatbázis Réteg](#adatbázis-réteg)
8. [API Dokumentáció](#api-dokumentáció)
9. [Konfigurációs Rendszer](#konfigurációs-rendszer)
10. [Fejlesztési Útmutató](#fejlesztési-útmutató)

---

## Projekt Áttekintés

Ez egy modern **ChatGPT Clone** alkalmazás, amely **Spring Boot 3.2.5** és **Spring AI 1.0.0-M6** technológiákra épül. Az alkalmazás egy teljes értékű AI-powered chat felületet biztosít, amely képes OpenAI API-val kommunikálni és beszélgetéseket kezelni.

### 🎯 Fő Jellemzők

- **Modern Spring Boot 3.x** architektúra Java 21-gyel
- **Spring AI** integráció OpenAI API-val
- **REST API** backend JSON kommunikációval
- **Responsive frontend** Tailwind CSS-sel és vanilla JavaScript-tel
- **PostgreSQL/H2** adatbázis támogatás
- **PWA (Progressive Web App)** funkciók
- **Docker** konténerizáció támogatás

---

## Architektúra

### 🏗️ Magas Szintű Architektúra

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│                 │    │                 │    │                 │
│   Frontend      │◄──►│   Spring Boot   │◄──►│   OpenAI API    │
│   (HTML/JS/CSS) │    │   Backend       │    │                 │
│                 │    │                 │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                              │
                              ▼
                       ┌─────────────────┐
                       │                 │
                       │   Database      │
                       │  (PostgreSQL)   │
                       │                 │
                       └─────────────────┘
```

### 🔧 Technológiai Stack

**Backend:**
- Spring Boot 3.2.5
- Spring AI 1.0.0-M6
- Spring Data JPA
- Spring Web
- Spring Validation
- PostgreSQL / H2

**Frontend:**
- HTML5 + Thymeleaf Templates
- Tailwind CSS
- Vanilla JavaScript
- PWA (Service Worker)

**Fejlesztői Eszközök:**
- Maven
- Spring Boot DevTools
- Docker
- Git

---

## Spring Boot Alapok

### 📦 Projekt Struktúra

```
src/main/java/com/ai/springboot/
├── Application.java              # Fő alkalmazás osztály
├── config/
│   └── EnvironmentConfigurer.java
├── constants/                    # Konstansok
│   ├── ApplicationConstants.java
│   ├── SecurityConstants.java
│   └── ValidationConstants.java
├── controller/                   # REST kontrollerek
│   ├── ChatController.java
│   └── WebController.java
├── dto/                         # Data Transfer Objects
│   ├── ChatResponse.java
│   ├── CreateChatRequest.java
│   ├── CreateMessageRequest.java
│   ├── ErrorResponse.java
│   ├── MessageResponse.java
│   └── UpdateChatRequest.java
├── entity/                      # JPA entitások
│   ├── Chat.java
│   └── Message.java
├── exception/                   # Egyedi kivételek
│   ├── AIServiceException.java
│   ├── ChatNotFoundException.java
│   ├── GlobalExceptionHandler.java
│   ├── MessageNotFoundException.java
│   └── ValidationException.java
├── repository/                  # JPA repository-k
│   ├── ChatRepository.java
│   └── MessageRepository.java
└── service/                     # Üzleti logika
    ├── AIService.java
    ├── ChatService.java
    └── MessageService.java
```

### 🚀 Application.java - Belépési Pont

```java
@SpringBootApplication
public class Application {
    private static final Logger logger = LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) {
        logger.info("Starting {} v{}", 
                   ApplicationConstants.APPLICATION_NAME, 
                   ApplicationConstants.APPLICATION_VERSION);
        
        SpringApplication application = createSpringApplication();
        configureApplication(application);
        application.run(args);
    }
}
```

**Magyarázat:**
- **@SpringBootApplication:** Kombinálja a `@Configuration`, `@EnableAutoConfiguration` és `@ComponentScan` annotációkat
- **Logolás:** SLF4J logger használata alkalmazás eseményeinek nyomon követésére
- **Moduláris:** A konfigurációs logika külön osztályba van kiszervezve

---

## Spring AI Integráció

### 🧠 AIService - AI Kommunikáció Központja

```java
@Service
public class AIService {
    private final ChatClient chatClient;
    private final InMemoryChatMemory chatMemory;
    
    public AIService(ChatClient.Builder chatClientBuilder) {
        this.chatMemory = new InMemoryChatMemory();
        this.chatClient = buildChatClient(chatClientBuilder);
    }
    
    public String generateResponse(String userMessage) {
        return chatClient.prompt()
                .user(userMessage)
                .call()
                .content();
    }
}
```

### 🔧 Spring AI Konfigurációs Elemek

**application.properties:**
```properties
# OpenAI Configuration
spring.ai.openai.api-key=${OPENAI_API_KEY:your-api-key-here}
spring.ai.openai.chat.options.model=gpt-3.5-turbo
spring.ai.openai.chat.options.temperature=0.7
spring.ai.openai.chat.options.max-tokens=1000
```

**Maven Függőségek:**
```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-openai-spring-boot-starter</artifactId>
    <version>${spring-ai.version}</version>
</dependency>
```

### 🧪 AI Szolgáltatás Funkciói

1. **Alapvető Válaszgenerálás:**
   - Felhasználói üzenet → AI válasz
   - Hibakezelés és timeout kezelés
   - Válasz validálás és szűrés

2. **Kontextus Kezelés:**
   - Beszélgetés történet megőrzése
   - Memory management conversation ID alapján
   - Hosszú beszélgetések optimalizálása

3. **Szolgáltatás Monitorozás:**
   - Health check végpontok
   - Availability checking
   - Performance metrics

---

## Backend Komponensek

### 🎛️ Controller Réteg

#### ChatController - REST API Végpontok

```java
@RestController
@RequestMapping("/api/chats")
public class ChatController {
    
    @GetMapping
    public ResponseEntity<List<ChatResponse>> getAllChats() {
        // Összes chat lekérése
    }
    
    @PostMapping
    public ResponseEntity<ChatResponse> createChat(@Valid @RequestBody CreateChatRequest request) {
        // Új chat létrehozása
    }
    
    @PostMapping("/{id}/messages")
    public ResponseEntity<MessageResponse> sendMessage(@PathVariable Long id, 
                                                      @Valid @RequestBody CreateMessageRequest request) {
        // Üzenet küldése és AI válasz generálása
    }
}
```

#### WebController - Frontend Kiszolgálás

```java
@Controller
public class WebController {
    
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("chats", chatService.getAllChats());
        return "index";
    }
    
    @GetMapping("/chat/{id}")
    public String chatPage(@PathVariable Long id, Model model) {
        // Chat oldal betöltése
    }
}
```

### 🏗️ Service Réteg

#### ChatService - Chat Üzleti Logika

```java
@Service
@Transactional
public class ChatService {
    
    public Chat createChat(String title) {
        String validatedTitle = validateAndNormalizeTitle(title);
        Chat chat = buildChat(validatedTitle);
        return persistChat(chat);
    }
    
    public List<Chat> getAllChats() {
        return chatRepository.findAllOrderByCreatedAtDesc();
    }
}
```

**Fő Funkciók:**
- Chat CRUD műveletek
- Címvalidálás és normalizálás
- Tranzakciós biztonság
- Hibakezelés és logolás

#### MessageService - Üzenet Kezelés

```java
@Service
@Transactional
public class MessageService {
    
    public Message createMessage(CreateMessageRequest request) {
        Chat chat = chatService.getChatById(request.chatId());
        Message message = buildMessage(request, chat);
        return messageRepository.save(message);
    }
}
```

### 🗃️ Repository Réteg

```java
@Repository
public interface ChatRepository extends JpaRepository<Chat, Long> {
    
    @Query("SELECT c FROM Chat c ORDER BY c.createdAt DESC")
    List<Chat> findAllOrderByCreatedAtDesc();
    
    List<Chat> findByTitleContainingIgnoreCase(String title);
    
    @Query("SELECT c FROM Chat c ORDER BY c.updatedAt DESC LIMIT ?1")
    List<Chat> findTopNChatsOrderByUpdatedAtDesc(int limit);
}
```

---

## Frontend Kapcsolatok

### 🌐 Frontend-Backend Kommunikáció

#### 1. Server-Side Rendering (SSR)
**Thymeleaf Templates:**
```html
<!-- index.html -->
<div th:each="chat : ${chats}" class="chat-item">
    <h3 th:text="${chat.title}">Chat Title</h3>
    <span th:text="${#temporals.format(chat.createdAt, 'MMM dd, yyyy')}">Date</span>
</div>
```

#### 2. AJAX API Hívások
**JavaScript Frontend Kommunikáció:**
```javascript
// Új chat létrehozása
async function createNewChat() {
    const response = await fetch('/api/chats', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ title: 'New conversation' })
    });
    
    if (response.ok) {
        const chat = await response.json();
        window.location.href = `/chat/${chat.id}`;
    }
}

// Üzenet küldése
async function sendMessage(chatId, message) {
    const response = await fetch(`/api/chats/${chatId}/messages`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ content: message })
    });
    
    return await response.json();
}
```

### 📱 Frontend Szolgáltatások

#### PWA (Progressive Web App) Funkciók
```javascript
// Service Worker regisztráció
navigator.serviceWorker.register('/sw.js');

// Install prompt kezelés
window.addEventListener('beforeinstallprompt', (e) => {
    e.preventDefault();
    showInstallButton();
});
```

#### Modern UI/UX Elemek
- **Tailwind CSS:** Utility-first CSS framework
- **Responsive Design:** Mobile-first megközelítés
- **Animációk:** Smooth transitions és hover effektek
- **Loading States:** Felhasználói visszajelzések
- **Error Handling:** Hibaüzenetek és retry mechanizmusok

---

## Adatbázis Réteg

### 🗄️ Entitás Modell

#### Chat Entitás
```java
@Entity
@Table(name = "chats")
public class Chat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(max = 255)
    @Column(nullable = false)
    private String title;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "chat", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<Message> messages = new ArrayList<>();
}
```

#### Message Entitás
```java
@Entity
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    @NotNull
    @Column(nullable = false)
    private MessageType type; // USER, ASSISTANT
    
    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id", nullable = false)
    @JsonBackReference
    private Chat chat;
}
```

### 🔗 Relacionális Kapcsolatok

```
Chat (1) ──────── (N) Message
  │                    │
  ├─ id               ├─ id
  ├─ title            ├─ type (USER/ASSISTANT)
  ├─ created_at       ├─ content
  ├─ updated_at       ├─ created_at
  └─ messages[]       └─ chat_id (FK)
```

### 🔧 Adatbázis Konfigurációk

**H2 (Fejlesztési):**
```properties
spring.datasource.url=jdbc:h2:mem:chatgpt_clone
spring.datasource.username=sa
spring.datasource.password=
spring.h2.console.enabled=true
spring.jpa.hibernate.ddl-auto=create-drop
```

**PostgreSQL (Produkciós):**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/chatgpt_clone
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

---

## API Dokumentáció

### 🔌 REST Végpontok

#### Chat Kezelés

**GET /api/chats**
```json
[
  {
    "id": 1,
    "title": "General Discussion",
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T11:45:00",
    "messageCount": 5
  }
]
```

**POST /api/chats**
```json
// Request
{
  "title": "New Chat"
}

// Response
{
  "id": 2,
  "title": "New Chat",
  "createdAt": "2024-01-15T12:00:00",
  "updatedAt": "2024-01-15T12:00:00",
  "messageCount": 0
}
```

**GET /api/chats/{id}**
```json
{
  "id": 1,
  "title": "General Discussion",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T11:45:00",
  "messageCount": 5
}
```

**PUT /api/chats/{id}**
```json
// Request
{
  "title": "Updated Chat Title"
}

// Response
{
  "id": 1,
  "title": "Updated Chat Title",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T12:30:00",
  "messageCount": 5
}
```

**DELETE /api/chats/{id}**
- Status: 204 No Content

#### Üzenet Kezelés

**GET /api/chats/{id}/messages**
```json
[
  {
    "id": 1,
    "type": "USER",
    "content": "Hello, how are you?",
    "createdAt": "2024-01-15T10:30:00",
    "chatId": 1
  },
  {
    "id": 2,
    "type": "ASSISTANT",
    "content": "Hello! I'm doing well, thank you for asking...",
    "createdAt": "2024-01-15T10:30:15",
    "chatId": 1
  }
]
```

**POST /api/chats/{id}/messages**
```json
// Request
{
  "content": "What is artificial intelligence?"
}

// Response
{
  "id": 3,
  "type": "ASSISTANT",
  "content": "Artificial intelligence (AI) is a branch of computer science...",
  "createdAt": "2024-01-15T10:35:00",
  "chatId": 1
}
```

#### Keresés

**GET /api/chats/search?q={searchTerm}**
```json
[
  {
    "id": 1,
    "title": "AI Discussion",
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T11:45:00",
    "messageCount": 8
  }
]
```

### 🌐 Web Végpontok

**GET /** - Főoldal
- Template: `index.html`
- Model: `chats` lista, `appName`, `appVersion`

**GET /chat/{id}** - Chat oldal
- Template: `chat.html`
- Model: `chat` objektum, `messages` lista

**GET /manifest.json** - PWA Manifest
- Dinamikusan generált PWA konfigurációs fájl

---

## Konfigurációs Rendszer

### 🔧 Environment Konfigurációk

#### application.properties (Alap)
```properties
# Alkalmazás konfiguráció
app.name=ChatGPT Clone
app.version=1.0.0
server.port=8080

# Adatbázis - H2 fejlesztéshez
spring.datasource.url=jdbc:h2:mem:chatgpt_clone
spring.jpa.hibernate.ddl-auto=create-drop

# OpenAI API
spring.ai.openai.api-key=${OPENAI_API_KEY:your-api-key-here}
spring.ai.openai.chat.options.model=gpt-3.5-turbo
spring.ai.openai.chat.options.temperature=0.7

# Logging
logging.level.com.ai.springboot=INFO
```

#### application-prod.properties (Produkciós)
```properties
# PostgreSQL produkciós adatbázis
spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:chatgpt_clone}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate

# Produkciós optimalizációk
spring.jpa.show-sql=false
logging.level.root=WARN
logging.level.com.ai.springboot=INFO
```

#### .env Fájl Támogatás
```bash
# .env
OPENAI_API_KEY=sk-your-actual-api-key-here
DB_USERNAME=postgres
DB_PASSWORD=secretpassword
DB_HOST=localhost
DB_PORT=5432
DB_NAME=chatgpt_clone
```

### 🔐 Biztonsági Konfiguráció

#### SecurityConstants.java
```java
public class SecurityConstants {
    public static final String CHAT_API_PATH = "/api/chats";
    public static final String MESSAGE_API_PATH = "/messages";
    public static final String DEFAULT_ALLOWED_ORIGINS = "http://localhost:8080";
    
    // CSRF védelem
    public static final String[] CSRF_IGNORE_PATHS = {
        "/api/**", "/h2-console/**"
    };
}
```

#### CORS Konfiguráció
```java
@CrossOrigin(origins = "${app.cors.allowed-origins:http://localhost:8080}")
```

---

## Fejlesztési Útmutató

### 🚀 Projekt Indítás

#### 1. Előfeltételek
```bash
# Java 21
java -version

# Maven 3.6+
mvn -version

# Node.js (opcionális, frontend fejlesztéshez)
node -version
```

#### 2. Projekt Klónozás és Indítás
```bash
# Repository klónozás
git clone <repository-url>
cd spring-boot

# Környezeti változók beállítása
cp .env.example .env
# .env fájl szerkesztése

# Alkalmazás indítása
./mvnw spring-boot:run

# Vagy különböző profilokkal
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

#### 3. Fejlesztői Eszközök

**Spring Boot DevTools:**
- Automatikus újraindítás kódváltozás esetén
- LiveReload támogatás
- Enhanced logging

**H2 Console:**
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:chatgpt_clone`
- Username: `sa`
- Password: (üres)

### 🔨 Építési Folyamat

#### Maven Lifecycle
```bash
# Fordítás
./mvnw compile

# Tesztek futtatása
./mvnw test

# Package létrehozása
./mvnw package

# Clean build
./mvnw clean package

# Docker image építése
./mvnw spring-boot:build-image
```

#### Docker Support
```dockerfile
FROM openjdk:21-jdk-slim
COPY target/chatgpt-clone-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### 🧪 Tesztelés

#### Unit Tesztek
```java
@ExtendWith(MockitoExtension.class)
class ChatServiceTest {
    
    @Mock
    private ChatRepository chatRepository;
    
    @InjectMocks
    private ChatService chatService;
    
    @Test
    void should_create_chat_with_valid_title() {
        // Given
        String title = "Test Chat";
        Chat expectedChat = new Chat(title);
        
        // When
        when(chatRepository.save(any(Chat.class))).thenReturn(expectedChat);
        Chat result = chatService.createChat(title);
        
        // Then
        assertThat(result.getTitle()).isEqualTo(title);
    }
}
```

#### Integration Tesztek
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
class ChatControllerIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void should_create_and_retrieve_chat() {
        // Create chat
        CreateChatRequest request = new CreateChatRequest("Test Chat");
        ResponseEntity<ChatResponse> createResponse = 
            restTemplate.postForEntity("/api/chats", request, ChatResponse.class);
        
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        
        // Retrieve chat
        Long chatId = createResponse.getBody().id();
        ResponseEntity<ChatResponse> getResponse = 
            restTemplate.getForEntity("/api/chats/" + chatId, ChatResponse.class);
        
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody().title()).isEqualTo("Test Chat");
    }
}
```

### 🐛 Debug és Troubleshooting

#### Logging Konfiguráció
```properties
# Debug szintű logolás
logging.level.com.ai.springboot=DEBUG
logging.level.org.springframework.ai=DEBUG
logging.level.org.hibernate.SQL=DEBUG

# SQL lekérdezések paraméterekkel
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
```

#### Gyakori Problémák

**1. OpenAI API Kulcs Hiba:**
```bash
# Ellenőrzés
curl -H "Authorization: Bearer $OPENAI_API_KEY" https://api.openai.com/v1/models

# Debug endpoint
curl http://localhost:8080/debug/ai-test?message=hello
```

**2. Adatbázis Kapcsolódási Probléma:**
```properties
# H2 konzol engedélyezése
spring.h2.console.enabled=true
spring.h2.console.settings.web-allow-others=true

# PostgreSQL debug
logging.level.org.postgresql=DEBUG
```

**3. CORS Probléma:**
```java
@CrossOrigin(origins = "*", allowedHeaders = "*")
// Fejlesztési környezetben
```

### 📈 Performance Optimalizáció

#### JPA Optimalizációk
```java
// Lazy loading
@OneToMany(fetch = FetchType.LAZY)
private List<Message> messages;

// Batch fetch
@BatchSize(size = 10)
private List<Message> messages;

// Query optimalizáció
@Query("SELECT c FROM Chat c LEFT JOIN FETCH c.messages WHERE c.id = :id")
Optional<Chat> findByIdWithMessages(@Param("id") Long id);
```

#### Caching
```java
@Service
@CacheConfig(cacheNames = "chats")
public class ChatService {
    
    @Cacheable(key = "#id")
    public Optional<Chat> findChatById(Long id) {
        return chatRepository.findById(id);
    }
    
    @CacheEvict(key = "#chat.id")
    public Chat updateChat(Chat chat) {
        return chatRepository.save(chat);
    }
}
```

---

## 🔧 Bővítési Lehetőségek

### 1. Felhasználó Kezelés
- Spring Security integráció
- JWT token alapú authentikáció
- User entitás és chat ownership

### 2. Real-time Kommunikáció
- WebSocket támogatás
- Server-Sent Events (SSE)
- Valós idejű üzenet stream

### 3. Advanced AI Funkciók
- Context window kezelés
- Conversation summarization
- Custom AI prompt templates

### 4. Monitoring és Observability
- Spring Boot Actuator
- Micrometer metrics
- Health check endpoints
- Application insights

### 5. Scalability
- Redis session store
- Database connection pooling
- Load balancing ready
- Horizontal scaling support

---

## 📚 További Dokumentációk

- [Spring AI Referencia](https://docs.spring.io/spring-ai/docs/current/reference/html/)
- [Spring Boot Útmutató](https://spring.io/guides/gs/spring-boot/)
- [OpenAI API Dokumentáció](https://platform.openai.com/docs)
- [Tailwind CSS Dokumentáció](https://tailwindcss.com/docs)

---

*Ez a dokumentáció élő dokumentum, amely a projekt fejlődésével együtt frissül. Kérjük, hogy változtatások esetén tartsa naprakészen.*