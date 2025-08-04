# Dokumentáció Index

## 📖 Elérhető Dokumentációk

### 🏠 [README.md](./README.md)
**Fő dokumentáció** - Teljes áttekintés a projektről
- Projekt áttekintés és jellemzők
- Részletes architektúra leírás
- Spring Boot és Spring AI működése
- Backend komponensek (Controller, Service, Repository, Entity)
- Frontend kapcsolatok és működés
- Adatbázis réteg és entitások
- API dokumentáció
- Konfigurációs rendszer
- Fejlesztési útmutató és troubleshooting

### 🏗️ [ARCHITECTURE.md](./ARCHITECTURE.md)
**Architektúra és működési elvek** - Mélyebb technikai részletek
- Spring AI működési elv és integráció
- Frontend-Backend adatfolyam részletesen
- Komponensek közötti kapcsolatok
- Konfigurációs rendszer működése
- Hibakezelési mechanizmusok
- Teljesítmény optimalizáció
- Kód példák és implementációs részletek

### 🚀 [QUICKSTART.md](./QUICKSTART.md)
**Gyors kezdési útmutató** - Azonnali használatba vétel
- Gyors indítási lépések
- Fejlesztői parancsok
- Tesztelési módszerek
- Hibakeresési tippek
- Gyakori problémák megoldása

---

## 🎯 Dokumentáció Használata

### Kezdő Fejlesztőknek
1. Kezdje a **[QUICKSTART.md](./QUICKSTART.md)**-del
2. Olvassa el a **[README.md](./README.md)** alapjait
3. Haladjon tovább az **[ARCHITECTURE.md](./ARCHITECTURE.md)**-re

### 🔧 [API_REFERENCE.md](./API_REFERENCE.md)
**API referencia dokumentáció** - Részletes API végpontok
- Teljes REST API dokumentáció
- Request/Response példák
- Error handling és status kódok
- Debug és health check endpoint-ok
- Web endpoint-ok és PWA funkciók

### Tapasztalt Fejlesztőknek
1. **[README.md](./README.md)** - gyors áttekintés
2. **[ARCHITECTURE.md](./ARCHITECTURE.md)** - implementációs részletek
3. **[API_REFERENCE.md](./API_REFERENCE.md)** - API végpontok

### Rendszergazdáknak
1. **[QUICKSTART.md](./QUICKSTART.md)** - telepítés és konfigurálás
2. **[README.md](./README.md)** - konfigurációs opciók
3. **[API_REFERENCE.md](./API_REFERENCE.md)** - health check endpoint-ok

---

## 📁 Projekt Struktúra Gyors Referencia

```
spring-boot/
├── docs/                           # 📚 Dokumentációk
│   ├── README.md                   # Fő dokumentáció  
│   ├── ARCHITECTURE.md             # Architektúra részletek
│   ├── QUICKSTART.md              # Gyors kezdés
│   ├── API_REFERENCE.md           # API dokumentáció
│   └── INDEX.md                   # Ez a fájl
├── src/main/java/com/ai/springboot/
│   ├── Application.java           # 🚀 Főosztály
│   ├── controller/                # 🎛️ REST API és Web
│   ├── service/                   # 🔧 Üzleti logika
│   ├── repository/                # 🗃️ Adatbázis réteg
│   ├── entity/                    # 📊 JPA entitások
│   ├── dto/                       # 📦 Data Transfer Objects
│   ├── exception/                 # 🚨 Hibakezelés
│   ├── config/                    # ⚙️ Konfigurációk
│   └── constants/                 # 📋 Konstansok
├── src/main/resources/
│   ├── templates/                 # 🌐 HTML template-ek
│   ├── static/                    # 📱 Frontend fájlok
│   └── application*.properties    # ⚙️ Konfigurációs fájlok
└── src/test/                      # 🧪 Tesztek
```

---

## 🔗 Fontos Linkek

### Külső Dokumentációk
- [Spring Boot Referencia](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring AI Dokumentáció](https://docs.spring.io/spring-ai/docs/current/reference/html/)
- [OpenAI API Dokumentáció](https://platform.openai.com/docs)
- [Thymeleaf Dokumentáció](https://www.thymeleaf.org/documentation.html)
- [Tailwind CSS Dokumentáció](https://tailwindcss.com/docs)

### Fejlesztői Eszközök
- [Maven Dokumentáció](https://maven.apache.org/guides/)
- [H2 Database](https://www.h2database.com/html/main.html)
- [PostgreSQL Dokumentáció](https://www.postgresql.org/docs/)

---

## 📋 Gyors Referencia Táblázatok

### Fő URL-ek (localhost:8080)

| URL | Leírás | Típus |
|-----|--------|-------|
| `/` | Főoldal | Web |
| `/chat/{id}` | Chat oldal | Web |
| `/api/chats` | Chat lista API | REST |
| `/api/chats/{id}/messages` | Üzenetek API | REST |
| `/h2-console` | H2 adatbázis konzol | Admin |
| `/debug/ai-test` | AI teszt oldal | Debug |
| `/debug/config` | Konfiguráció státusz | Debug |

### Fő Osztályok és Felelősségek

| Osztály | Réteg | Felelősség |
|---------|-------|------------|
| `Application` | Main | Alkalmazás belépési pont |
| `ChatController` | Controller | REST API végpontok |
| `WebController` | Controller | Web oldalak kiszolgálása |
| `AIService` | Service | OpenAI API kommunikáció |
| `ChatService` | Service | Chat üzleti logika |
| `MessageService` | Service | Üzenet kezelés |
| `Chat` | Entity | Chat adatmodell |
| `Message` | Entity | Üzenet adatmodell |
| `ChatRepository` | Repository | Chat adatbázis műveletek |
| `MessageRepository` | Repository | Üzenet adatbázis műveletek |

### Konfigurációs Profilok

| Profil | Leírás | Adatbázis | Használat |
|--------|--------|-----------|-----------|
| `default` | Alapértelmezett | H2 (memória) | Fejlesztés |
| `dev` | Fejlesztői | H2 (memória) | Aktív fejlesztés |
| `h2` | H2 specifikus | H2 (fájl) | Tesztelés |
| `postgres` | PostgreSQL | PostgreSQL | Teszt/Prod |
| `prod` | Produkciós | PostgreSQL | Éles környezet |

---

*A dokumentációk folyamatosan frissülnek a projekt fejlődésével. Kérjük, hogy mindig a legfrissebb verziót használja.*