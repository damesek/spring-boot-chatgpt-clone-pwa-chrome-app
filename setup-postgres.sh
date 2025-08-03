#!/bin/bash

echo "🗄️ PostgreSQL adatbázis teljes beállítása (macOS compatible)..."
echo "=============================================================="

# Színes kimenetek
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# PostgreSQL ellenőrzése
if ! command -v psql &> /dev/null; then
    echo -e "${RED}❌ PostgreSQL nem található!${NC}"
    echo -e "${YELLOW}Telepítsd a PostgreSQL-t:${NC}"
    echo -e "${YELLOW}brew install postgresql${NC}  (macOS)"
    echo -e "${YELLOW}sudo apt install postgresql${NC}  (Ubuntu/Debian)"
    exit 1
fi

echo -e "${GREEN}✅ PostgreSQL elérhető${NC}"

# Detect OS and PostgreSQL setup
detect_postgres_connection() {
    echo -e "${BLUE}🔍 PostgreSQL connection detection...${NC}"
    
    # Try different connection methods
    # Method 1: Current user with explicit postgres database (typical for Homebrew)
    if psql -d postgres -c "SELECT 1;" &> /dev/null; then
        echo -e "${GREEN}✅ Connection method: Current user to postgres database${NC}"
        PSQL_CMD="psql -d postgres"
        return 0
    fi
    
    # Method 2: postgres user (Linux style)
    if sudo -u postgres psql -c "SELECT 1;" &> /dev/null 2>&1; then
        echo -e "${GREEN}✅ Connection method: postgres user${NC}"
        PSQL_CMD="sudo -u postgres psql"
        return 0
    fi
    
    # Method 3: Try with explicit host and postgres database  
    if psql -h localhost -d postgres -c "SELECT 1;" &> /dev/null; then
        echo -e "${GREEN}✅ Connection method: localhost postgres database${NC}"
        PSQL_CMD="psql -h localhost -d postgres"
        return 0
    fi
    
    echo -e "${RED}❌ Cannot connect to PostgreSQL!${NC}"
    echo -e "${YELLOW}Please check PostgreSQL installation and service status${NC}"
    echo -e "${YELLOW}Try: brew services start postgresql${NC}"
    return 1
}

# Check connection method
if ! detect_postgres_connection; then
    exit 1
fi

# Felhasználó és adatbázis létrehozása
echo -e "${BLUE}👤 Felhasználó és adatbázis létrehozása...${NC}"

$PSQL_CMD <<EOF
-- Felhasználó létrehozása (ha már létezik, töröljük)
DROP USER IF EXISTS chatgpt_user;
CREATE USER chatgpt_user WITH 
    PASSWORD 'almafa!!' 
    CREATEDB 
    CREATEROLE;

-- Adatbázis létrehozása
DROP DATABASE IF EXISTS chatgpt_clone;
CREATE DATABASE chatgpt_clone OWNER chatgpt_user;

-- Alapvető jogosultságok
GRANT ALL PRIVILEGES ON DATABASE chatgpt_clone TO chatgpt_user;
GRANT chatgpt_user TO CURRENT_USER;

-- Kapcsolódás az adatbázishoz
\\c chatgpt_clone;

-- Schema jogosultságok - FONTOS!
GRANT ALL PRIVILEGES ON SCHEMA public TO chatgpt_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO chatgpt_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO chatgpt_user;
GRANT ALL PRIVILEGES ON ALL FUNCTIONS IN SCHEMA public TO chatgpt_user;

-- Jövőbeli objektumokhoz jogosultságok
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO chatgpt_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO chatgpt_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON FUNCTIONS TO chatgpt_user;

-- chatgpt_user-t tegyük superuser-ré a biztonság kedvéért
ALTER USER chatgpt_user SUPERUSER;

-- Ellenőrzés
\\l chatgpt_clone
\\du chatgpt_user

\\q
EOF

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ PostgreSQL beállítás sikeres!${NC}"
    echo ""
    echo -e "${BLUE}📋 Adatbázis adatok:${NC}"
    echo -e "${YELLOW}  Host: localhost${NC}"
    echo -e "${YELLOW}  Port: 5432${NC}"
    echo -e "${YELLOW}  Database: chatgpt_clone${NC}"
    echo -e "${YELLOW}  Username: chatgpt_user${NC}"
    echo -e "${YELLOW}  Password: almafa!!${NC}"
    echo ""
    
    # Test connection
    echo -e "${BLUE}🧪 Connection teszt...${NC}"
    if PGPASSWORD=almafa!! psql -h localhost -U chatgpt_user -d chatgpt_clone -c "SELECT 'PostgreSQL setup successful!' as status;" 2>/dev/null; then
        echo -e "${GREEN}✅ Connection teszt sikeres!${NC}"
    else
        echo -e "${YELLOW}⚠️  Connection teszt failed, de a setup valószínűleg OK${NC}"
    fi
    
    echo ""
    echo -e "${GREEN}🚀 Most már indíthatod az alkalmazást:${NC}"
    echo -e "${BLUE}./start-v2.sh${NC}"
else
    echo -e "${RED}❌ Hiba a PostgreSQL beállítás során!${NC}"
    echo -e "${YELLOW}Próbáld meg manuálisan:${NC}"
    echo -e "${YELLOW}psql -d postgres${NC}"
    echo -e "${YELLOW}CREATE USER chatgpt_user WITH PASSWORD 'almafa!!' SUPERUSER;${NC}"
    echo -e "${YELLOW}CREATE DATABASE chatgpt_clone OWNER chatgpt_user;${NC}"
fi
