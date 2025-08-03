#!/bin/bash

# 🚀 ChatGPT Clone - Enhanced Startup Script v2.1  
# Modern JAR-based approach with DevTools fixes + PostgreSQL Support

echo "🚀 ChatGPT Clone v2.1 - Enhanced Startup"
echo "========================================"

# Színes kimenetek
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
PURPLE='\033[0;35m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

# Global variables
DATABASE_TYPE=""
SPRING_PROFILE=""
JAR_FILE="target/chatgpt-clone-0.0.1-SNAPSHOT.jar"

# Banner
show_banner() {
    cat << "EOF"
   _____ _           _    _____ _____ _______   _____ _                  
  / ____| |         | |  / ____|  __ \__   __| / ____| |                 
 | |    | |__   __ _| |_| |  __| |__) | | |   | |    | | ___  _ __   ___ 
 | |    | '_ \ / _` | __| | |_ |  ___/  | |   | |    | |/ _ \| '_ \ / _ \
 | |____| | | | (_| | |_| |__| | |      | |   | |____| | (_) | | | |  __/
  \_____|_| |_|\__,_|\__|\_____|_|      |_|    \_____|_|\___/|_| |_|\___|
                                                                        
EOF
    echo -e "${CYAN}Modern Spring Boot + Spring AI ChatGPT Clone${NC}"
    echo -e "${PURPLE}v2.1 - JAR & Maven modes + Database options${NC}"
    echo ""
}

# ===== SYSTEM CHECKS =====

check_requirements() {
    echo -e "${BLUE}📋 System Requirements Check${NC}"
    
    # Java check
    if ! command -v java &> /dev/null; then
        echo -e "${RED}❌ Java not found! Install Java 17+${NC}"
        exit 1
    fi
    
    JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | sed 's/\..*//')
    if [ "$JAVA_VERSION" -lt 17 ]; then
        echo -e "${RED}❌ Java version too old! Required: Java 17+${NC}"
        exit 1
    fi
    echo -e "${GREEN}✅ Java $JAVA_VERSION installed${NC}"
    
    # Maven check
    if ! command -v mvn &> /dev/null; then
        echo -e "${RED}❌ Maven not found! Install Maven${NC}"
        exit 1
    fi
    echo -e "${GREEN}✅ Maven installed${NC}"
    
    # Memory check
    TOTAL_MEM=$(( $(getconf _PHYS_PAGES) * $(getconf PAGE_SIZE) / (1024*1024*1024) ))
    echo -e "${GREEN}✅ System Memory: ${TOTAL_MEM}GB${NC}"
    
    echo ""
}

check_postgresql_service() {
    echo -e "${BLUE}🗄️ PostgreSQL Service Check${NC}"
    
    # Check if PostgreSQL is installed
    if ! command -v psql &> /dev/null; then
        echo -e "${RED}❌ PostgreSQL not installed!${NC}"
        echo -e "${YELLOW}Install PostgreSQL:${NC}"
        echo -e "${YELLOW}  macOS: brew install postgresql${NC}"
        echo -e "${YELLOW}  Ubuntu: sudo apt install postgresql${NC}"
        return 1
    fi
    
    # Check if PostgreSQL service is running
    if ! pg_isready -h localhost -p 5432 &> /dev/null; then
        echo -e "${YELLOW}⚠️  PostgreSQL service not running${NC}"
        echo -e "${BLUE}Starting PostgreSQL service...${NC}"
        
        # Try to start PostgreSQL (macOS)
        if command -v brew &> /dev/null; then
            brew services start postgresql || {
                echo -e "${RED}❌ Failed to start PostgreSQL via brew${NC}"
                echo -e "${YELLOW}Try manually: brew services start postgresql${NC}"
                return 1
            }
        # Try to start PostgreSQL (Linux)
        elif command -v systemctl &> /dev/null; then
            sudo systemctl start postgresql || {
                echo -e "${RED}❌ Failed to start PostgreSQL via systemctl${NC}"
                echo -e "${YELLOW}Try manually: sudo systemctl start postgresql${NC}"
                return 1
            }
        else
            echo -e "${YELLOW}Please start PostgreSQL manually${NC}"
            return 1
        fi
        
        # Wait and check again
        sleep 2
        if ! pg_isready -h localhost -p 5432 &> /dev/null; then
            echo -e "${RED}❌ PostgreSQL still not responding${NC}"
            return 1
        fi
    fi
    
    echo -e "${GREEN}✅ PostgreSQL service is running${NC}"
    
    # Test database connection and permissions
    if PGPASSWORD=almafa!! psql -h localhost -U chatgpt_user -d chatgpt_clone -c "SELECT 1;" &> /dev/null; then
        echo -e "${GREEN}✅ Database connection successful${NC}"
        
        # Test CREATE permission
        if PGPASSWORD=almafa!! psql -h localhost -U chatgpt_user -d chatgpt_clone -c "CREATE TABLE IF NOT EXISTS test_permissions (id int); DROP TABLE IF EXISTS test_permissions;" &> /dev/null; then
            echo -e "${GREEN}✅ Database permissions OK${NC}"
        else
            echo -e "${YELLOW}⚠️  Database permissions issue - running fix...${NC}"
            if [ -f "./fix-postgres.sh" ]; then
                ./fix-postgres.sh
            else
                echo -e "${RED}❌ fix-postgres.sh not found${NC}"
                return 1
            fi
        fi
    else
        echo -e "${YELLOW}⚠️  Database or user doesn't exist${NC}"
        echo -e "${BLUE}Setting up database...${NC}"
        
        if [ -f "./setup-postgres.sh" ]; then
            ./setup-postgres.sh
        else
            echo -e "${YELLOW}Run setup-postgres.sh to create database${NC}"
            return 1
        fi
    fi
    
    echo ""
    return 0
}

# ===== ENVIRONMENT LOADING =====

load_environment() {
    echo -e "${BLUE}🔑 Environment Configuration${NC}"
    
    if [ -f ".env" ]; then
        echo -e "${GREEN}✅ .env file found, loading...${NC}"
        export $(cat .env | grep -v '#' | xargs)
        
        if [ -n "$SPRING_AI_OPENAI_API_KEY" ]; then
            echo -e "${GREEN}✅ OpenAI API key loaded${NC}"
            
            # Test API key format
            if [[ $SPRING_AI_OPENAI_API_KEY == sk-* ]]; then
                echo -e "${GREEN}✅ API key format looks correct${NC}"
            else
                echo -e "${YELLOW}⚠️  API key format may be incorrect${NC}"
            fi
        else
            echo -e "${YELLOW}⚠️  OpenAI API key not set in .env file${NC}"
        fi
    else
        echo -e "${YELLOW}⚠️  .env file not found${NC}"
        echo -e "${BLUE}Create one with your OpenAI API key:${NC}"
        echo -e "${YELLOW}echo 'SPRING_AI_OPENAI_API_KEY=sk-your-api-key' > .env${NC}"
    fi
    echo ""
}

# ===== DATABASE SELECTION =====

choose_database() {
    echo -e "${BLUE}🗄️ Database Selection${NC}"
    echo ""
    echo "1. 💾 H2 Database (In-Memory, Quick Start)"
    echo "2. 🐘 PostgreSQL (Persistent, Production-Ready)"
    echo ""
    read -p "Choose database (1-2) [1]: " DB_CHOICE
    DB_CHOICE=${DB_CHOICE:-1}
    
    case $DB_CHOICE in
        1)
            DATABASE_TYPE="h2"
            SPRING_PROFILE="h2"
            echo -e "${GREEN}✅ Selected: H2 In-Memory Database${NC}"
            ;;
        2)
            DATABASE_TYPE="postgres"
            SPRING_PROFILE="postgres"
            echo -e "${GREEN}✅ Selected: PostgreSQL Database${NC}"
            
            # Check PostgreSQL availability
            if ! check_postgresql_service; then
                echo -e "${RED}❌ PostgreSQL setup failed${NC}"
                echo -e "${YELLOW}Falling back to H2 database${NC}"
                DATABASE_TYPE="h2"
                SPRING_PROFILE="h2"
            fi
            ;;
        *)
            echo -e "${YELLOW}Invalid choice, using H2 database${NC}"
            DATABASE_TYPE="h2"
            SPRING_PROFILE="h2"
            ;;
    esac
    echo ""
}

# ===== STARTUP OPTIONS =====

show_startup_options() {
    echo -e "${BLUE}🎯 Startup Options${NC}"
    echo ""
    echo "1. 🚀 JAR Build & Run (Recommended - No DevTools issues)"
    echo "2. 📦 Maven Run (Development mode)"
    echo "3. 🔧 Debug Mode (JAR with debug logging)"
    echo "4. 📊 Quick Health Check"
    echo "5. 🗄️ Database Management"
    echo ""
    read -p "Choose option (1-5) [1]: " STARTUP_CHOICE
    STARTUP_CHOICE=${STARTUP_CHOICE:-1}
    echo ""
}

# ===== BUILD AND RUN MODES =====

jar_build_and_run() {
    echo -e "${GREEN}🚀 JAR Build & Run Mode ($(echo $DATABASE_TYPE | tr '[:lower:]' '[:upper:]'))${NC}"
    echo -e "${BLUE}This is the most stable approach (no DevTools conflicts)${NC}"
    echo ""
    
    # Clean and build
    echo -e "${BLUE}🧹 Cleaning project...${NC}"
    mvn clean -q
    
    echo -e "${BLUE}📦 Building JAR (skipping tests for speed)...${NC}"
    mvn package -DskipTests -q
    
    if [ $? -ne 0 ]; then
        echo -e "${RED}❌ Build failed!${NC}"
        echo -e "${YELLOW}Try with verbose output: mvn clean package -DskipTests${NC}"
        exit 1
    fi
    
    # Check if JAR exists
    if [ ! -f "$JAR_FILE" ]; then
        echo -e "${RED}❌ JAR file not found: $JAR_FILE${NC}"
        echo -e "${YELLOW}Check build output for errors${NC}"
        exit 1
    fi
    
    echo -e "${GREEN}✅ Build successful!${NC}"
    echo -e "${BLUE}JAR size: $(du -h "$JAR_FILE" | cut -f1)${NC}"
    echo ""
    
    # Run JAR with appropriate profile
    echo -e "${GREEN}🎉 Starting ChatGPT Clone with $(echo $DATABASE_TYPE | tr '[:lower:]' '[:upper:]') database...${NC}"
    show_endpoints
    
    java -jar "$JAR_FILE" --spring.profiles.active="$SPRING_PROFILE"
}

maven_run() {
    echo -e "${GREEN}📦 Maven Development Mode ($(echo $DATABASE_TYPE | tr '[:lower:]' '[:upper:]'))${NC}"
    echo -e "${YELLOW}⚠️  Note: DevTools may cause restart loops${NC}"
    echo ""
    
    echo -e "${BLUE}🔨 Compiling...${NC}"
    mvn compile -q
    
    if [ $? -ne 0 ]; then
        echo -e "${RED}❌ Compilation failed!${NC}"
        exit 1
    fi
    
    echo -e "${GREEN}✅ Compilation successful!${NC}"
    echo ""
    
    echo -e "${GREEN}🎉 Starting with Maven...${NC}"
    show_endpoints
    
    mvn spring-boot:run -Dspring-boot.run.profiles="$SPRING_PROFILE"
}

debug_mode() {
    echo -e "${GREEN}🔧 Debug Mode ($(echo $DATABASE_TYPE | tr '[:lower:]' '[:upper:]'))${NC}"
    echo -e "${BLUE}JAR with enhanced logging${NC}"
    echo ""
    
    # Build if needed
    if [ ! -f "$JAR_FILE" ]; then
        echo -e "${BLUE}📦 Building JAR first...${NC}"
        mvn clean package -DskipTests -q
        
        if [ $? -ne 0 ]; then
            echo -e "${RED}❌ Build failed!${NC}"
            exit 1
        fi
    fi
    
    echo -e "${GREEN}🎉 Starting in Debug Mode...${NC}"
    show_endpoints
    echo -e "${YELLOW}📊 Enhanced logging enabled${NC}"
    echo ""
    
    java -jar "$JAR_FILE" \
        --spring.profiles.active="$SPRING_PROFILE" \
        --logging.level.com.ai.springboot=DEBUG \
        --logging.level.org.springframework.ai=DEBUG \
        --logging.level.org.springframework.web=DEBUG \
        --logging.level.org.springframework.jdbc=DEBUG
}

# ===== UTILITY FUNCTIONS =====

show_endpoints() {
    echo -e "${CYAN}🌐 Available at: http://localhost:8080${NC}"
    echo -e "${CYAN}🤖 AI Test: http://localhost:8080/test-ai${NC}"
    echo -e "${CYAN}🔧 Config: http://localhost:8080/debug/config${NC}"
    
    if [ "$DATABASE_TYPE" = "h2" ]; then
        echo -e "${CYAN}💾 H2 Console: http://localhost:8080/h2-console${NC}"
        echo -e "${BLUE}   JDBC URL: jdbc:h2:mem:chatgpt_clone${NC}"
        echo -e "${BLUE}   User: sa | Password: (empty)${NC}"
    else
        echo -e "${CYAN}🐘 PostgreSQL: localhost:5432/chatgpt_clone${NC}"
        echo -e "${BLUE}   User: chatgpt_user | Password: almafa!!${NC}"
    fi
    
    echo -e "${YELLOW}📱 PWA: Installable as web app${NC}"
    echo -e "${RED}🛑 Stop: Ctrl+C${NC}"
    echo ""
}

health_check() {
    echo -e "${GREEN}📊 Quick Health Check${NC}"
    echo ""
    
    # Check if app is running
    if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo -e "${GREEN}✅ Application is running${NC}"
        
        # Test endpoints
        echo -e "${BLUE}Testing endpoints...${NC}"
        
        # Health endpoint
        HEALTH=$(curl -s http://localhost:8080/actuator/health)
        echo -e "${GREEN}✅ Health: $HEALTH${NC}"
        
        # Config endpoint
        if curl -s http://localhost:8080/debug/config | grep -q "Configuration Status"; then
            echo -e "${GREEN}✅ Configuration endpoint working${NC}"
        else
            echo -e "${YELLOW}⚠️  Configuration endpoint not responding${NC}"
        fi
        
        # AI test
        if curl -s "http://localhost:8080/test-ai?message=test" | grep -q "test"; then
            echo -e "${GREEN}✅ AI endpoint working${NC}"
        else
            echo -e "${YELLOW}⚠️  AI endpoint may have issues${NC}"
        fi
        
        # Database specific checks
        if [ "$DATABASE_TYPE" = "postgres" ]; then
            if PGPASSWORD=almafa!! psql -h localhost -U chatgpt_user -d chatgpt_clone -c "SELECT 1;" &> /dev/null; then
                echo -e "${GREEN}✅ PostgreSQL connection working${NC}"
            else
                echo -e "${YELLOW}⚠️  PostgreSQL connection issues${NC}"
            fi
        fi
        
    else
        echo -e "${RED}❌ Application is not running${NC}"
        echo -e "${BLUE}Start the application first${NC}"
    fi
    
    echo ""
    read -p "Press Enter to continue..."
    main_menu
}

database_management() {
    echo -e "${GREEN}🗄️ Database Management${NC}"
    echo ""
    echo "1. 🔧 Setup PostgreSQL (create user & database)"
    echo "2. 🛠️  Fix PostgreSQL permissions"
    echo "3. 📊 PostgreSQL status check"
    echo "4. 🔄 Start/Stop PostgreSQL service"
    echo "5. ⬅️  Back to main menu"
    echo ""
    read -p "Choose option (1-5): " DB_MGMT_CHOICE
    
    case $DB_MGMT_CHOICE in
        1)
            if [ -f "./setup-postgres.sh" ]; then
                ./setup-postgres.sh
            else
                echo -e "${RED}❌ setup-postgres.sh not found${NC}"
            fi
            ;;
        2)
            if [ -f "./fix-postgres.sh" ]; then
                ./fix-postgres.sh
            else
                echo -e "${RED}❌ fix-postgres.sh not found${NC}"
            fi
            ;;
        3)
            check_postgresql_service
            ;;
        4)
            echo -e "${BLUE}PostgreSQL Service Control${NC}"
            echo "1. Start PostgreSQL"
            echo "2. Stop PostgreSQL"
            read -p "Choose (1-2): " SERVICE_CHOICE
            
            if [ "$SERVICE_CHOICE" = "1" ]; then
                if command -v brew &> /dev/null; then
                    brew services start postgresql
                elif command -v systemctl &> /dev/null; then
                    sudo systemctl start postgresql
                fi
            elif [ "$SERVICE_CHOICE" = "2" ]; then
                if command -v brew &> /dev/null; then
                    brew services stop postgresql
                elif command -v systemctl &> /dev/null; then
                    sudo systemctl stop postgresql
                fi
            fi
            ;;
        5)
            main_menu
            return
            ;;
        *)
            echo -e "${RED}Invalid option${NC}"
            ;;
    esac
    
    echo ""
    read -p "Press Enter to continue..."
    database_management
}

cleanup_on_exit() {
    echo ""
    echo -e "${YELLOW}🧹 Cleanup on exit...${NC}"
    echo -e "${GREEN}✅ ChatGPT Clone stopped${NC}"
    echo -e "${BLUE}Thank you for using ChatGPT Clone!${NC}"
}

# ===== MAIN MENU =====

main_menu() {
    clear
    show_banner
    
    # Choose database if not already selected
    if [ -z "$DATABASE_TYPE" ]; then
        choose_database
    fi
    
    show_startup_options
    
    case $STARTUP_CHOICE in
        1)
            jar_build_and_run
            ;;
        2)
            maven_run
            ;;
        3)
            debug_mode
            ;;
        4)
            health_check
            ;;
        5)
            database_management
            ;;
        *)
            echo -e "${RED}Invalid option. Using default (JAR mode)${NC}"
            jar_build_and_run
            ;;
    esac
}

# ===== MAIN EXECUTION =====

# Trap Ctrl+C for cleanup
trap cleanup_on_exit EXIT INT TERM

# Check requirements
check_requirements

# Load environment
load_environment

# Show main menu
main_menu
