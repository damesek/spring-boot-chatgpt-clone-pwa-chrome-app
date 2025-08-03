# 🚀 ChatGPT Clone - Spring Boot

## 🎉 Sikeres konfiguráció!

**✅ OpenAI API kulcs beállítva**  
**💰 GPT-3.5-turbo modell aktiválva** (Legolcsóbb)  
**💾 H2 adatbázis kész**

### 💰 GPT-3.5-turbo előnyök:
- 💵 **Legolcsóbb** OpenAI modell ($0.0005 / 1K token)
- ⚡ **Szuper gyors** válaszidő
- 🔄 **Tökéletes fejlesztéshez** és teszteléshez
- 💬 **Jó minőségű** chat és szöveggeneralás
- 🔧 **100% Spring AI kompatibilis**

## 🗄️ Adatbázis opciók

### Option A: H2 adatbázis (ajánlott fejlesztéshez)

**Legegyszerűbb módszer - azonnal működik!**

```bash
# Script-ek futtathatóvá tétele
chmod +x ~/Documents/Codes/ai/spring/spring-boot/*.sh

# Indítás H2 adatbázissal
./start-h2.sh
```

**Előnyök:**
- Nincs külön telepítés szükséges
- Automatikusan létrehozza a táblákat
- H2 Console elérhető: http://localhost:8080/h2-console
- Tökéletes fejlesztéshez és teszteléshez

### Option B: PostgreSQL beállítása

Ha mindenképpen PostgreSQL-t akarsz használni:

```bash
# 1. Teljes PostgreSQL beállítás (új adatbázis és felhasználó)
chmod +x setup-postgres.sh
./setup-postgres.sh

# 2. VAGY csak jogosultságok javítása (ha már létezik)
./fix-postgres.sh

# 3. Alkalmazás indítása
./start.sh
```

**PostgreSQL adatok:**
- Host: localhost:5432
- Database: chatgpt_clone  
- Username: chatgpt_user
- Password: almafa!!

## 🔧 Elérhető endpoint-ok

- **Főoldal**: http://localhost:8080
- **Debug konfiguráció**: http://localhost:8080/debug/config
- **H2 Console** (ha H2-t használsz): http://localhost:8080/h2-console

## 🔑 OpenAI API konfiguráció

A `.env` fájl sikeresen be van állítva:
```bash
SPRING_AI_OPENAI_API_KEY=your-openai-api-key-here...
```

## 🐛 Debug információk

Ha problémákba ütközöl:

1. **Konfiguráció ellenőrzése**: http://localhost:8080/debug/config
2. **Log-ok figyelése**: Az alkalmazás indításakor láthatod a státuszt
3. **H2 adatbázis ellenőrzése**: H2 Console-on keresztül

## 🏁 Gyors start

```bash
# 1. Script-ek futtathatóvá tétele
chmod +x *.sh

# 2. H2 adatbázissal indítás (ajánlott)
./start-h2.sh

# VAGY PostgreSQL teljes beállítás
./setup-postgres.sh
./start.sh
```

## 📜 Elérhető script-ek

- **`start-h2.sh`** - H2 adatbázissal indítás (ajánlott, gyors)
- **`setup-postgres.sh`** - PostgreSQL teljes beállítás (új felhasználó + adatbázis)
- **`fix-postgres.sh`** - PostgreSQL jogosultságok javítása (meglévő DB-hez)
- **`start.sh`** - Normál indítás PostgreSQL-lel

## 📝 Következő lépések

1. Alkalmazás indítása (H2 ajánlott)
2. Böngészőben megnyitás: http://localhost:8080
3. ChatGPT funkciók tesztelése
4. H2 Console használata adatok megtekintésére

---

**Status**: ✅ OpenAI API konfiguráció kész, GPT-3.5-turbo aktiválva, alkalmazás kész!

**Modell információ**: Legolcsóbb és leggyorsabb modell fejlesztéshez
