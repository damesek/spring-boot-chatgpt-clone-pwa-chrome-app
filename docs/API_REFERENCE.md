# API Referencia Dokumentáció

## 📋 Tartalomjegyzék

1. [API Áttekintés](#api-áttekintés)
2. [Authentication](#authentication)
3. [Chat API](#chat-api)
4. [Message API](#message-api)
5. [Web Endpoints](#web-endpoints)
6. [Debug Endpoints](#debug-endpoints)
7. [Error Handling](#error-handling)
8. [Response Formats](#response-formats)

---

## API Áttekintés

### Base URL
```
http://localhost:8080
```

### Content Type
```
Content-Type: application/json
Accept: application/json
```

### API Versions
- **Current Version:** v1 (implicit, no versioning in URLs yet)
- **API Prefix:** `/api`

---

## Authentication

**Jelenleg nincs authentication implementálva.** Minden endpoint nyilvánosan elérhető.

*Jövőbeli fejlesztések:*
- JWT Token alapú authentication
- API Key authentication
- Rate limiting

---

## Chat API

### 📋 Chat Lista Lekérése

**GET** `/api/chats`

Visszaadja az összes chat-et létrehozás dátuma szerint csökkenő sorrendben.

#### Request
```http
GET /api/chats HTTP/1.1
Host: localhost:8080
Accept: application/json
```

#### Response
```json
[
  {
    "id": 1,
    "title": "General Discussion", 
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T11:45:00",
    "messageCount": 5
  },
  {
    "id": 2,
    "title": "Technical Questions",
    "createdAt": "2024-01-14T15:20:00", 
    "updatedAt": "2024-01-14T16:30:00",
    "messageCount": 12
  }
]
```

#### Response Status
- **200 OK** - Sikeres lekérés
- **500 Internal Server Error** - Szerver hiba

---

### 📝 Új Chat Létrehozása

**POST** `/api/chats`

Új chat létrehozása megadott címmel.

#### Request
```http
POST /api/chats HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "title": "My New Chat"
}
```

#### Request Body
```json
{
  "title": "string" // Kötelező, 1-255 karakter
}
```

#### Response
```json
{
  "id": 3,
  "title": "My New Chat",
  "createdAt": "2024-01-15T12:00:00",
  "updatedAt": "2024-01-15T12:00:00", 
  "messageCount": 0
}
```

#### Response Status
- **200 OK** - Chat sikeresen létrehozva
- **400 Bad Request** - Érvénytelen kérés (pl. üres cím)
- **500 Internal Server Error** - Szerver hiba

#### Validation Rules
- `title`: Nem lehet üres, maximum 255 karakter
- Ha üres címet ad meg, alapértelmezett "New Chat" cím lesz használva

---

### 🔍 Chat Lekérése ID Alapján

**GET** `/api/chats/{id}`

Egy konkrét chat lekérése ID alapján.

#### Request
```http
GET /api/chats/1 HTTP/1.1
Host: localhost:8080
Accept: application/json
```

#### Response
```json
{
  "id": 1,
  "title": "General Discussion",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T11:45:00",
  "messageCount": 5
}
```

#### Response Status
- **200 OK** - Chat sikeresen lekérve
- **404 Not Found** - Chat nem található
- **400 Bad Request** - Érvénytelen ID formátum

---

### ✏️ Chat Cím Módosítása

**PUT** `/api/chats/{id}`

Meglévő chat címének módosítása.

#### Request
```http
PUT /api/chats/1 HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "title": "Updated Chat Title"
}
```

#### Request Body
```json
{
  "title": "string" // Kötelező, 1-255 karakter
}
```

#### Response
```json
{
  "id": 1,
  "title": "Updated Chat Title",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T12:30:00",
  "messageCount": 5
}
```

#### Response Status
- **200 OK** - Chat cím sikeresen frissítve
- **404 Not Found** - Chat nem található
- **400 Bad Request** - Érvénytelen kérés

---

### 🗑️ Chat Törlése

**DELETE** `/api/chats/{id}`

Chat és az összes hozzá tartozó üzenet törlése.

#### Request
```http
DELETE /api/chats/1 HTTP/1.1
Host: localhost:8080
```

#### Response
Nincs response body.

#### Response Status
- **204 No Content** - Chat sikeresen törölve
- **404 Not Found** - Chat nem található
- **500 Internal Server Error** - Szerver hiba

---

### 🔍 Chat Keresés

**GET** `/api/chats/search`

Chat-ek keresése cím alapján.

#### Request
```http
GET /api/chats/search?q=discussion HTTP/1.1
Host: localhost:8080
Accept: application/json
```

#### Query Parameters
- `q` (string, optional): Keresési kifejezés. Ha üres, az összes chat visszaadásra kerül.

#### Response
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

#### Response Status
- **200 OK** - Keresés sikeresen végrehajtva
- **500 Internal Server Error** - Szerver hiba

---

## Message API

### 📬 Chat Üzenetek Lekérése

**GET** `/api/chats/{id}/messages`

Egy chat összes üzenetének lekérése időrend szerint.

#### Request
```http
GET /api/chats/1/messages HTTP/1.1
Host: localhost:8080
Accept: application/json
```

#### Response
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
    "content": "Hello! I'm doing well, thank you for asking. How can I assist you today?",
    "createdAt": "2024-01-15T10:30:15",
    "chatId": 1
  }
]
```

#### Message Types
- `USER` - Felhasználói üzenet
- `ASSISTANT` - AI válasz

#### Response Status
- **200 OK** - Üzenetek sikeresen lekérve
- **404 Not Found** - Chat nem található
- **500 Internal Server Error** - Szerver hiba

---

### 💬 Üzenet Küldése és AI Válasz

**POST** `/api/chats/{id}/messages`

Üzenet küldése egy chat-hez és AI válasz generálása.

#### Request
```http
POST /api/chats/1/messages HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "content": "What is artificial intelligence?"
}
```

#### Request Body
```json
{
  "content": "string" // Kötelező, 1-10000 karakter
}
```

#### Response
```json
{
  "id": 4,
  "type": "ASSISTANT", 
  "content": "Artificial intelligence (AI) is a branch of computer science that focuses on creating systems capable of performing tasks that typically require human intelligence. These tasks include learning, reasoning, problem-solving, perception, and language understanding...",
  "createdAt": "2024-01-15T10:35:00",
  "chatId": 1
}
```

#### Működési Folyamat
1. **Felhasználói üzenet mentése** - A küldött üzenet `USER` típusként kerül mentésre
2. **AI válasz generálása** - OpenAI API hívás a Spring AI-n keresztül
3. **AI válasz mentése** - A generált válasz `ASSISTANT` típusként kerül mentésre
4. **AI válasz visszaküldése** - A kliens az AI választ kapja meg

#### Response Status
- **200 OK** - Üzenet sikeresen feldolgozva és AI válasz generálva
- **404 Not Found** - Chat nem található
- **400 Bad Request** - Érvénytelen üzenet (üres, túl hosszú)
- **503 Service Unavailable** - AI szolgáltatás nem elérhető
- **500 Internal Server Error** - Szerver hiba

#### Validation Rules
- `content`: Nem lehet üres, maximum 10,000 karakter
- Chat ID-nek létező chat-hez kell tartoznia

---

## Web Endpoints

### 🏠 Főoldal

**GET** `/`

Főoldal betöltése chat listával.

#### Response
HTML oldal Thymeleaf template alapján.

#### Template Variables
- `chats` - Az összes chat lista
- `appName` - Alkalmazás neve
- `appVersion` - Alkalmazás verziója

---

### 💬 Chat Oldal

**GET** `/chat/{id}`

Chat oldal betöltése üzenetekkel.

#### Request
```http
GET /chat/1 HTTP/1.1
Host: localhost:8080
```

#### Query Parameters
- `prompt` (string, optional): URL-ből átadott üzenet, amely automatikusan küldésre kerül

#### Response
HTML oldal a chat üzenetekkel.

#### Template Variables
- `chat` - Chat objektum
- `appName` - Alkalmazás neve
- `urlPrompt` - URL-ből átadott prompt (ha van)

#### Behavior
- Ha a chat ID nem létezik, átirányítás a főoldalra
- Ha `prompt` paraméter van, automatikusan megjelenik az üzenet input mezőben

---

### 📱 PWA Manifest

**GET** `/manifest.json`

Progressive Web App manifest fájl dinamikus generálása.

#### Response
```json
{
  "name": "ChatGPT Clone - AI Powered Conversations",
  "short_name": "ChatGPT Clone",
  "description": "Modern AI chat interface with offline support. 5 conversations ready.",
  "version": "1.0.0",
  "start_url": "/",
  "scope": "/",
  "display": "standalone",
  "orientation": "portrait-primary",
  "theme_color": "#3b82f6",
  "background_color": "#0f172a",
  "categories": ["productivity", "utilities", "communication", "ai"],
  "icons": [...]
}
```

#### Features
- Dinamikusan generált tartalom
- Aktív chat szám beágyazása
- Cache headers (1 óra)

---

### 🤖 Robots.txt

**GET** `/robots.txt`

SEO robots.txt fájl generálása.

#### Response
```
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
Disallow: /debug/

Sitemap: http://localhost:8080/sitemap.xml
```

---

### 🗺️ Sitemap.xml

**GET** `/sitemap.xml`

SEO sitemap generálása.

#### Response
```xml
<?xml version="1.0" encoding="UTF-8"?>
<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
  <url>
    <loc>http://localhost:8080/</loc>
    <lastmod>2024-01-15</lastmod>
    <changefreq>daily</changefreq>
    <priority>1.0</priority>
  </url>
</urlset>
```

---

## Debug Endpoints

### 🧪 AI Teszt

**GET** `/debug/ai-test`

AI szolgáltatás tesztelése egyszerű üzenettel.

#### Request
```http
GET /debug/ai-test?message=Hello&json=true HTTP/1.1
Host: localhost:8080
```

#### Query Parameters
- `message` (string, default: "Hello, how are you?"): Teszt üzenet
- `json` (boolean, default: false): JSON formátumú válasz kérése

#### JSON Response (json=true)
```json
{
  "success": true,
  "model": "gpt-3.5-turbo",
  "input": "Hello",
  "output": "Hello! How can I assist you today?",
  "timestamp": "2024-01-15T10:30:00"
}
```

#### HTML Response (json=false)
Stílusos HTML oldal az AI teszt eredményével.

#### Error Response
```json
{
  "success": false,
  "error": "AI service unavailable",
  "timestamp": "2024-01-15T10:30:00"
}
```

---

### ⚙️ Konfigurációs Státusz

**GET** `/debug/config`

Alkalmazás konfiguráció állapotának ellenőrzése.

#### Request
```http
GET /debug/config?json=true HTTP/1.1
Host: localhost:8080
```

#### Query Parameters
- `json` (boolean, default: false): JSON formátumú válasz kérése

#### JSON Response
```json
{
  "environment": {
    "loaded": true,
    "apiKeyConfigured": true,
    "databaseConfigured": true,
    "corsConfigured": true,
    "score": 100.0
  },
  "aiService": {
    "available": true,
    "model": "gpt-3.5-turbo",
    "temperature": 0.7,
    "maxTokens": 1000
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

#### HTML Response
Stílusos HTML oldal a konfigurációs információkkal.

---

### 🏥 Részletes Health Check

**GET** `/health/detailed`

Részletes rendszer állapot ellenőrzése.

#### Response
```json
{
  "status": "HEALTHY",
  "components": {
    "aiService": {
      "status": "UP"
    },
    "database": {
      "status": "UP",
      "totalChats": 15
    },
    "environment": {
      "status": "UP"
    }
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

#### Health Status Values
- `HEALTHY` - Minden szolgáltatás működik
- `DEGRADED` - Egy vagy több szolgáltatás problémás
- `UNHEALTHY` - Kritikus szolgáltatások nem működnek

---

### 🧠 AI Health Check

**GET** `/health/ai`

AI szolgáltatás specifikus health check.

#### Response (Healthy)
```json
{
  "status": "UP",
  "model": "gpt-3.5-turbo",
  "testResponse": "Hello! How can I assist you today?",
  "timestamp": "2024-01-15T10:30:00"
}
```

#### Response (Unhealthy)
```json
{
  "status": "DOWN",
  "error": "OpenAI API key not configured",
  "timestamp": "2024-01-15T10:30:00"
}
```

---

## Error Handling

### Standard Error Response Format

```json
{
  "error": "ERROR_CODE",
  "message": "Human readable error message",
  "details": "Additional error details (optional)",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/chats/999" 
}
```

### Error Codes

#### Client Errors (4xx)

| HTTP Status | Error Code | Description |
|-------------|------------|-------------|
| 400 | `VALIDATION_ERROR` | Érvénytelen kérés vagy adatok |
| 404 | `CHAT_NOT_FOUND` | Chat nem található |
| 404 | `MESSAGE_NOT_FOUND` | Üzenet nem található |
| 400 | `INVALID_REQUEST` | Rossz kérés formátum |

#### Server Errors (5xx)

| HTTP Status | Error Code | Description |
|-------------|------------|-------------|
| 500 | `INTERNAL_SERVER_ERROR` | Általános szerver hiba |
| 503 | `AI_SERVICE_ERROR` | AI szolgáltatás nem elérhető |
| 503 | `SERVICE_UNAVAILABLE` | Szolgáltatás átmenetileg nem elérhető |

### Example Error Responses

#### Chat Not Found
```json
{
  "error": "CHAT_NOT_FOUND",
  "message": "Chat with ID 999 not found",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/chats/999"
}
```

#### Validation Error
```json
{
  "error": "VALIDATION_ERROR", 
  "message": "Title cannot be empty",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/chats"
}
```

#### AI Service Error
```json
{
  "error": "AI_SERVICE_ERROR",
  "message": "Failed to generate AI response",
  "details": "OpenAI API rate limit exceeded",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/chats/1/messages"
}
```

---

## Response Formats

### Chat Response
```typescript
interface ChatResponse {
  id: number;
  title: string;
  createdAt: string; // ISO 8601 format
  updatedAt: string; // ISO 8601 format  
  messageCount: number;
}
```

### Message Response
```typescript
interface MessageResponse {
  id: number;
  type: "USER" | "ASSISTANT";
  content: string;
  createdAt: string; // ISO 8601 format
  chatId: number;
}
```

### Error Response
```typescript
interface ErrorResponse {
  error: string;        // Error code
  message: string;      // Human readable message
  details?: string;     // Optional additional details
  timestamp: string;    // ISO 8601 format
  path?: string;        // Request path that caused the error
}
```

---

## Rate Limiting

**Jelenleg nincs implementálva**, de tervezett jövőbeli fejlesztés:

- **API Rate Limits:** 100 kérés/perc per IP
- **AI API Limits:** OpenAI API limitek szerint
- **Burst Limits:** 10 egyidejű kérés

---

## Pagination

**Jelenleg nincs implementálva**, de tervezett a chat és üzenet listáknál:

### Jövőbeli Query Parameters
- `page` (int, default: 0): Oldal szám
- `size` (int, default: 20): Oldal méret
- `sort` (string): Rendezési szempont

### Jövőbeli Response Headers
- `X-Total-Count`: Összes elem szám
- `X-Page-Count`: Összes oldal szám
- `X-Current-Page`: Aktuális oldal szám

---

*Ez az API dokumentáció élő dokumentum, amely a fejlesztés során folyamatosan frissül. Kérjük, hogy mindig a legfrissebb verziót használja.*