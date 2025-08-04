# Gyors Kezdési Útmutató - ChatGPT Clone

## 🚀 Gyors Indítás

### 1. Előfeltételek Ellenőrzése

```bash
# Java 21 telepítve van?
java -version

# Maven telepítve van?
mvn -version

# Git telepítve van?
git --version
```

### 2. Projekt Beállítás

```bash
# 1. Lépjen a projekt könyvtárába
cd ~/Documents/Codes/ai/spring/spring-boot

# 2. Hozzon létre .env fájlt
cp .env.example .env

# 3. Szerkessze a .env fájlt
nano .env
```

### 3. .env Fájl Konfigurálása

```bash
# .env
OPENAI_API_KEY=sk-your-actual-openai-api-key-here
DB_USERNAME=sa
DB_PASSWORD=
DB_HOST=localhost
DB_PORT=5432
DB_NAME=chatgpt_clone
```

### 4. Alkalmazás Indítása

```bash
# Alapértelmezett profillal (H2 adatbázis)
./mvnw spring-boot:run

# Vagy fejlesztői profillal
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Vagy produkciós profillal (PostgreSQL szükséges)
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

### 5. Alkalmazás Elérése

- **Weboldal:** http://localhost:8080
- **H2 Console:** http://localhost:8080/h2-console
- **AI Test:** http://localhost:8080/debug/ai-test
- **API Docs:** http://localhost:8080/debug/config

---

## 🎯 Fő Komponensek Áttekintése

### Backend Komponensek

```
src/main/java/com/ai/springboot/
├── Application.java                    # Főosztály
├── controller/
│   ├── ChatController.java            # REST API végpontok
│   └── WebController.java             # Web oldalak
├── service/
│   ├── AIService.java                 # OpenAI API integráció
│   ├── ChatService.java               # Chat üzleti logika
│   └── MessageService.java            # Üzenet kezelés
├── entity/
│   ├── Chat.java                      # Chat entitás
│   └── Message.java                   # Üzenet entitás
└── repository/
    ├── ChatRepository.java            # Chat adatbázis műveletek
    └── MessageRepository.java         # Üzenet adatbázis műveletek
```

### Frontend Komponensek

```
src/main/resources/
├── templates/
│   ├── index.html                     # Főoldal
│   ├── chat.html                      # Chat oldal
│   └── layout/base.html               # Alap layout
└── static/
    ├── js/
    │   ├── app.js                     # Főoldal JavaScript
    │   ├── chat.js                    # Chat JavaScript
    │   └── utils.js                   # Segédfunkciók
    └── css/
        └── style.css                  # Stílusok
```

---

## 🔧 Fejlesztői Parancsok

### Maven Parancsok

```bash
# Projekt fordítása
./mvnw compile

# Tesztek futtatása
./mvnw test

# JAR fájl létrehozása
./mvnw package

# Minden törlése és újraépítése
./mvnw clean package

# DevTools újraindítás
# (automatikus, ha DevTools engedélyezve van)
```

### Docker Parancsok

```bash
# Docker image építése
./mvnw spring-boot:build-image

# Docker konténer futtatása
docker run -p 8080:8080 chatgpt-clone:0.0.1-SNAPSHOT
```

### Adatbázis Parancsok

```bash
# H2 Console elérése
# Böngészőben: http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:chatgpt_clone
# User: sa
# Password: (üres)

# PostgreSQL beállítása (ha szükséges)
createdb chatgpt_clone
psql chatgpt_clone < sql/init.sql
```

---

## 🧪 Tesztelés

### API Tesztelés cURL-lel

```bash
# Összes chat lekérése
curl http://localhost:8080/api/chats

# Új chat létrehozása
curl -X POST http://localhost:8080/api/chats \
  -H "Content-Type: application/json" \
  -d '{"title": "Test Chat"}'

# Üzenet küldése (chat ID = 1)
curl -X POST http://localhost:8080/api/chats/1/messages \
  -H "Content-Type: application/json" \
  -d '{"content": "Hello, AI!"}'

# Chat törlése
curl -X DELETE http://localhost:8080/api/chats/1
```

### AI Szolgáltatás Tesztelése

```bash
# Egyszerű AI teszt
curl "http://localhost:8080/debug/ai-test?message=Hello"

# JSON válasz kérése
curl "http://localhost:8080/debug/ai-test?message=Hello&json=true"

# Konfigurációs státusz ellenőrzése
curl http://localhost:8080/debug/config
```

---

## 🎨 Frontend Fejlesztés

### JavaScript Fájlok Módosítása

1. **app.js** - Főoldal funkcionalitás
   - Chat lista betöltése
   - Új chat létrehozása
   - PWA funkciók

2. **chat.js** - Chat oldal funkcionalitás
   - Üzenetek megjelenítése
   - Üzenet küldése
   - Valós idejű frissítések

3. **utils.js** - Közös segédfunkciók
   - API hívások
   - Hibakezelés
   - Utility funkciók

### CSS Testreszabás

A projekt **Tailwind CSS**-t használ, így a stílusok közvetlenül a HTML-ben vannak definiálva:

```html
<div class="bg-gray-800 rounded-lg p-4 hover:bg-gray-700 transition-colors">
    <!-- Tartalom -->
</div>
```

---

## 🔍 Hibakeresés

### Gyakori Problémák

#### 1. OpenAI API Kulcs Hiba

**Probléma:** "AI Service Error" vagy "Unauthorized" üzenet

**Megoldás:**
```bash
# Ellenőrizze az API kulcsot
curl -H "Authorization: Bearer $OPENAI_API_KEY" \
     https://api.openai.com/v1/models

# .env fájl ellenőrzése
cat .env | grep OPENAI_API_KEY

# Tesztelje az AI szolgáltatást
curl "http://localhost:8080/debug/ai-test?message=test"
```

#### 2. Adatbázis Kapcsolódási Hiba

**Probléma:** "Connection refused" vagy "Database error"

**Megoldás:**
```bash
# H2 konzol ellenőrzése
# Böngésző: http://localhost:8080/h2-console

# PostgreSQL állapot ellenőrzése (ha használja)
pg_ctl status

# Alkalmazás logok ellenőrzése
tail -f app.log
```

#### 3. Port Foglaltsági Hiba

**Probléma:** "Port 8080 already in use"

**Megoldás:**
```bash
# Port felszabadítása
lsof -ti:8080 | xargs kill -9

# Másik port használata
./mvnw spring-boot:run -Dserver.port=8081
```

### Debug Módok

#### 1. Verbose Logging

```properties
# application-dev.properties
logging.level.com.ai.springboot=DEBUG
logging.level.org.springframework.ai=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

#### 2. Profile Aktiválás

```bash
# Debug profil
./mvnw spring-boot:run -Dspring.profiles.active=dev,debug

# Több profil egyszerre
./mvnw spring-boot:run -Dspring.profiles.active=dev,h2,debug
```

---

## 📚 Hasznos Linkek

### Dokumentációk
- [Spring Boot Dokumentáció](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring AI Dokumentáció](https://docs.spring.io/spring-ai/docs/current/reference/html/)
- [OpenAI API Dokumentáció](https://platform.openai.com/docs)
- [Tailwind CSS Dokumentáció](https://tailwindcss.com/docs)

### Fejlesztői Eszközök
- [H2 Database Console](http://localhost:8080/h2-console)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
- [Maven Wrapper](https://maven.apache.org/wrapper/)

### API Tesztelés
- [Postman](https://www.postman.com/)
- [Insomnia](https://insomnia.rest/)
- [cURL](https://curl.se/)

---

## 🚨 Fontos Megjegyzések

### Biztonsági Figyelmeztetések

1. **API Kulcsok:**
   - Soha ne commitolja az API kulcsokat
   - Használjon `.env` fájlt vagy környezeti változókat
   - Produkciós környezetben titkosítsa az érzékeny adatokat

2. **CORS Beállítások:**
   - Fejlesztési környezetben: `*` megengedett
   - Produkciós környezetben: csak megbízható domain-ek

3. **Adatbázis:**
   - H2 csak fejlesztéshez használandó
   - Produkciós környezetben PostgreSQL vagy MySQL ajánlott

### Teljesítmény Tippek

1. **Adatbázis:**
   - Indexek használata gyakori lekérdezéseknél
   - Connection pooling konfigurálása
   - Lazy loading optimalizálása

2. **AI API:**
   - Response caching implementálása
   - Rate limiting figyelése
   - Timeout beállítások optimalizálása

3. **Frontend:**
   - JavaScript minifikálás
   - CSS optimalizálás
   - Image lazy loading

---

*Ez az útmutató gyors áttekintést ad a projekt használatáról és fejlesztéséről. Részletesebb információkért olvassa el a teljes dokumentációt a `docs/README.md` fájlban.*