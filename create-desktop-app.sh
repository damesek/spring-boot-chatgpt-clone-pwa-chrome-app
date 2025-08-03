#!/bin/bash

# 🖥️ ChatGPT Clone - Desktop App Creator
# Creates a desktop shortcut and launches the app in headless browser mode

echo "🖥️ ChatGPT Clone - Desktop App Setup"
echo "===================================="

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
PURPLE='\033[0;35m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

# Configuration
APP_NAME="ChatGPT Clone"
APP_URL="http://localhost:8080"
ICON_PATH="$HOME/.local/share/icons/chatgpt-clone.png"
DESKTOP_FILE="$HOME/.local/share/applications/chatgpt-clone.desktop"
SCRIPT_PATH="$HOME/.local/bin/chatgpt-clone"

# Functions
create_icon() {
    echo -e "${BLUE}🎨 Creating app icon...${NC}"
    
    # Create icon directory
    mkdir -p "$(dirname "$ICON_PATH")"
    
    # Create SVG icon (base64 encoded PNG will be generated)
    cat > /tmp/chatgpt-clone.svg << 'EOF'
<svg width="512" height="512" viewBox="0 0 512 512" xmlns="http://www.w3.org/2000/svg">
  <defs>
    <linearGradient id="bg" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" style="stop-color:#3b82f6;stop-opacity:1" />
      <stop offset="100%" style="stop-color:#8b5cf6;stop-opacity:1" />
    </linearGradient>
  </defs>
  <rect width="512" height="512" rx="128" fill="url(#bg)"/>
  <circle cx="256" cy="200" r="80" fill="white" opacity="0.9"/>
  <rect x="176" y="280" width="160" height="40" rx="20" fill="white" opacity="0.9"/>
  <rect x="196" y="340" width="120" height="30" rx="15" fill="white" opacity="0.7"/>
  <rect x="216" y="390" width="80" height="20" rx="10" fill="white" opacity="0.5"/>
</svg>
EOF

    # Convert SVG to PNG using available tools
    if command -v convert &> /dev/null; then
        convert /tmp/chatgpt-clone.svg "$ICON_PATH"
        echo -e "${GREEN}✅ Icon created with ImageMagick${NC}"
    elif command -v rsvg-convert &> /dev/null; then
        rsvg-convert -w 512 -h 512 /tmp/chatgpt-clone.svg -o "$ICON_PATH"
        echo -e "${GREEN}✅ Icon created with rsvg-convert${NC}"
    else
        # Fallback: copy a generic icon or create a simple one
        echo -e "${YELLOW}⚠️  No SVG converter found, using fallback${NC}"
        # Create a simple colored square as fallback
        echo "iVBORw0KGgoAAAANSUhEUgAAACAAAAAgCAYAAABzenr0AAAABHNCSVQICAgIfAhkiAAAAAlwSFlzAAAAdgAAAHYBTnsmCAAAABl0RVh0U29mdHdhcmUAd3d3Lmlua3NjYXBlLm9yZ5vuPBoAAAGnSURBVFiFtZc9SwNBEIafRFsrwcJCG1sLG1sLbW1sbG1tbGxsbW1tbGxsrQUrG1sLbSy0sbGxsLGxsbGxsRGxsLGxsRFsbGxsLGxsrASxsLGxsRGLBRsLbSy0sRFL" | base64 -d > "$ICON_PATH" 2>/dev/null || {
            # Ultimate fallback: create directory and skip icon
            touch "$ICON_PATH"
        }
    fi
    
    rm -f /tmp/chatgpt-clone.svg
}

create_launcher_script() {
    echo -e "${BLUE}📄 Creating launcher script...${NC}"
    
    # Create bin directory
    mkdir -p "$(dirname "$SCRIPT_PATH")"
    
    # Create launcher script
    cat > "$SCRIPT_PATH" << 'EOF'
#!/bin/bash

# ChatGPT Clone Desktop Launcher
APP_URL="http://localhost:8080"
APP_NAME="ChatGPT Clone"

# Function to check if server is running
check_server() {
    curl -s --connect-timeout 2 "$APP_URL" > /dev/null 2>&1
    return $?
}

# Function to start server
start_server() {
    echo "🚀 Starting ChatGPT Clone server..."
    
    # Try to find and run the start script
    SCRIPT_DIR="$HOME/Documents/Codes/ai/spring/spring-boot"
    
    if [ -f "$SCRIPT_DIR/start-v2.sh" ]; then
        cd "$SCRIPT_DIR"
        gnome-terminal --title="ChatGPT Clone Server" -- bash -c "./start-v2.sh; read -p 'Press Enter to close...'"
        sleep 3
    else
        notify-send "ChatGPT Clone" "Server script not found at $SCRIPT_DIR/start-v2.sh" --icon=dialog-error
        exit 1
    fi
}

# Function to launch browser
launch_browser() {
    # Try different browser commands for app mode
    if command -v google-chrome &> /dev/null; then
        google-chrome --app="$APP_URL" --new-window --disable-web-security --disable-features=TranslateUI --disable-extensions --disable-plugins --disable-popup-blocking --disable-default-apps > /dev/null 2>&1 &
    elif command -v chromium-browser &> /dev/null; then
        chromium-browser --app="$APP_URL" --new-window --disable-web-security --disable-features=TranslateUI --disable-extensions --disable-plugins > /dev/null 2>&1 &
    elif command -v firefox &> /dev/null; then
        firefox --new-window --kiosk "$APP_URL" > /dev/null 2>&1 &
    else
        # Fallback to default browser
        xdg-open "$APP_URL" > /dev/null 2>&1 &
    fi
}

# Main execution
echo "🖥️ Launching $APP_NAME..."

if check_server; then
    echo "✅ Server is already running"
    launch_browser
else
    echo "⚠️ Server is not running, starting..."
    start_server
    
    # Wait for server to start
    echo "⏳ Waiting for server to start..."
    for i in {1..30}; do
        if check_server; then
            echo "✅ Server started successfully"
            launch_browser
            exit 0
        fi
        sleep 1
    done
    
    echo "❌ Failed to start server"
    notify-send "ChatGPT Clone" "Failed to start server" --icon=dialog-error
    exit 1
fi
EOF

    chmod +x "$SCRIPT_PATH"
    echo -e "${GREEN}✅ Launcher script created${NC}"
}

create_desktop_file() {
    echo -e "${BLUE}🖥️ Creating desktop entry...${NC}"
    
    # Create applications directory
    mkdir -p "$(dirname "$DESKTOP_FILE")"
    
    # Create desktop file
    cat > "$DESKTOP_FILE" << EOF
[Desktop Entry]
Version=1.0
Type=Application
Name=$APP_NAME
Comment=AI-Powered Chat Application
Exec=$SCRIPT_PATH
Icon=$ICON_PATH
Terminal=false
Categories=Office;Network;Chat;
Keywords=AI;Chat;GPT;Assistant;Conversation;
StartupNotify=true
MimeType=text/html;
Actions=NewChat;Settings;

[Desktop Action NewChat]
Name=New Chat
Exec=$SCRIPT_PATH

[Desktop Action Settings]
Name=Settings
Exec=$SCRIPT_PATH
EOF

    # Make desktop file executable
    chmod +x "$DESKTOP_FILE"
    
    # Update desktop database
    if command -v update-desktop-database &> /dev/null; then
        update-desktop-database "$HOME/.local/share/applications" 2>/dev/null
    fi
    
    echo -e "${GREEN}✅ Desktop entry created${NC}"
}

install_app() {
    echo -e "${PURPLE}📦 Installing ChatGPT Clone Desktop App...${NC}"
    echo ""
    
    # Create all components
    create_icon
    create_launcher_script
    create_desktop_file
    
    echo ""
    echo -e "${GREEN}🎉 Installation completed successfully!${NC}"
    echo ""
    echo -e "${CYAN}📍 App Location:${NC}"
    echo -e "   Script: $SCRIPT_PATH"
    echo -e "   Desktop: $DESKTOP_FILE"
    echo -e "   Icon: $ICON_PATH"
    echo ""
    echo -e "${YELLOW}🚀 How to use:${NC}"
    echo -e "   1. Search for '$APP_NAME' in your applications menu"
    echo -e "   2. Or run: $SCRIPT_PATH"
    echo -e "   3. The app will start the server and open in browser app mode"
    echo ""
    echo -e "${BLUE}💡 Tips:${NC}"
    echo -e "   • Pin the app to your taskbar for quick access"
    echo -e "   • The app will automatically start the Spring Boot server"
    echo -e "   • Close the terminal window to stop the server"
    echo ""
}

uninstall_app() {
    echo -e "${RED}🗑️ Uninstalling ChatGPT Clone Desktop App...${NC}"
    
    rm -f "$SCRIPT_PATH"
    rm -f "$DESKTOP_FILE" 
    rm -f "$ICON_PATH"
    
    # Update desktop database
    if command -v update-desktop-database &> /dev/null; then
        update-desktop-database "$HOME/.local/share/applications" 2>/dev/null
    fi
    
    echo -e "${GREEN}✅ App uninstalled successfully${NC}"
}

# Main menu
show_menu() {
    echo -e "${BLUE}Choose an option:${NC}"
    echo "1. 📦 Install Desktop App"
    echo "2. 🗑️ Uninstall Desktop App"
    echo "3. 🚀 Launch App"
    echo "4. ❌ Exit"
    echo ""
    read -p "Enter your choice (1-4): " choice
    
    case $choice in
        1)
            install_app
            ;;
        2)
            uninstall_app
            ;;
        3)
            if [ -x "$SCRIPT_PATH" ]; then
                exec "$SCRIPT_PATH"
            else
                echo -e "${RED}❌ App not installed. Please install first.${NC}"
            fi
            ;;
        4)
            echo -e "${BLUE}👋 Goodbye!${NC}"
            exit 0
            ;;
        *)
            echo -e "${RED}❌ Invalid choice${NC}"
            show_menu
            ;;
    esac
}

# Check if running with arguments
if [ $# -eq 0 ]; then
    show_menu
else
    case $1 in
        install)
            install_app
            ;;
        uninstall)
            uninstall_app
            ;;
        launch)
            if [ -x "$SCRIPT_PATH" ]; then
                exec "$SCRIPT_PATH"
            else
                echo -e "${RED}❌ App not installed${NC}"
                exit 1
            fi
            ;;
        *)
            echo "Usage: $0 [install|uninstall|launch]"
            exit 1
            ;;
    esac
fi
