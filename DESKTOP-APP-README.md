# 🖥️ ChatGPT Clone - Desktop App Installation

Transform your ChatGPT Clone into a full desktop application! Choose between **PWA (recommended)** or **Desktop Shortcut** methods.

## 🎯 Installation Methods

### 🥇 **Method 1: PWA (Progressive Web App) - RECOMMENDED**

The easiest and most modern approach:

1. **Start the application:**
   ```bash
   ./start-v2.sh
   ```

2. **Open in Chrome/Edge/Safari:**
   ```
   http://localhost:8080
   ```

3. **Install the PWA:**
   - **Chrome/Edge:** Look for the "Install" button in the address bar or the download icon in the top-right
   - **Safari:** Click Share → Add to Dock
   - **Automatic:** If supported, you'll see a blue download icon appear automatically

4. **Launch:** Find "ChatGPT Clone" in your applications and launch it!

**✅ PWA Benefits:**
- ✨ Automatic updates
- 📱 Native app-like experience  
- 🔄 Offline support (cached conversations)
- 🚀 Fast startup
- 💾 Small footprint

---

### 🥈 **Method 2: Desktop Shortcut (Linux/macOS)**

For systems that don't support PWA or prefer a custom launcher:

1. **Make the script executable:**
   ```bash
   chmod +x create-desktop-app.sh
   ```

2. **Run the installer:**
   ```bash
   ./create-desktop-app.sh
   ```

3. **Choose option 1** (Install Desktop App)

4. **Find the app** in your applications menu: "ChatGPT Clone"

**✅ Desktop Shortcut Benefits:**
- 🖥️ Native desktop integration
- 🚀 Automatic server startup
- 🔧 Customizable launcher
- 📍 Appears in application menu

---

## 🎮 **Method 3: Manual Browser App Mode**

Launch directly in app mode:

### **Chrome/Chromium:**
```bash
google-chrome --app=http://localhost:8080 --new-window
```

### **Firefox:**
```bash
firefox --new-window --kiosk http://localhost:8080
```

### **Safari (macOS):**
```bash
open -a Safari http://localhost:8080
```
Then: View → Enter Full Screen

---

## 🛠️ Usage Instructions

### **Starting the App**

1. **PWA:** Click the desktop icon (server must be running separately)
2. **Desktop Shortcut:** Click the icon (automatically starts server)
3. **Manual:** Start server first, then open browser

### **Server Management**

**Start Server:**
```bash
./start-v2.sh
```

**Stop Server:** 
- Press `Ctrl+C` in the terminal
- Or close the terminal window

### **Updating the App**

- **PWA:** Updates automatically when you restart
- **Desktop Shortcut:** Re-run the installer to update
- **Manual:** Just refresh the browser

---

## 🔧 Advanced Configuration

### **Custom App Icon**

Replace the icon by editing:
```bash
$HOME/.local/share/icons/chatgpt-clone.png
```

### **Custom Launch URL**

Edit the launcher script:
```bash
$HOME/.local/bin/chatgpt-clone
```

Change `APP_URL="http://localhost:8080"` to your preferred URL.

### **Browser Selection**

The desktop app tries browsers in this order:
1. Google Chrome (app mode)
2. Chromium (app mode)  
3. Firefox (kiosk mode)
4. Default browser (fallback)

---

## 🐛 Troubleshooting

### **PWA Install Button Not Showing**

1. Make sure you're using Chrome, Edge, or Safari
2. The site must be served over HTTPS or localhost
3. Try refreshing the page
4. Check browser console for errors

### **Desktop App Won't Start**

1. **Check server path:** Edit the launcher script and verify the path to `start-v2.sh`
2. **Check permissions:** 
   ```bash
   chmod +x $HOME/.local/bin/chatgpt-clone
   ```
3. **Check dependencies:** Ensure curl is installed

### **App Icon Missing**

1. **Install image tools:**
   ```bash
   # Ubuntu/Debian
   sudo apt install imagemagick librsvg2-bin
   
   # macOS
   brew install imagemagick librsvg
   ```

2. **Re-run installer:**
   ```bash
   ./create-desktop-app.sh
   ```

### **Server Won't Start Automatically**

Edit the launcher script and update the `SCRIPT_DIR` path:
```bash
SCRIPT_DIR="/path/to/your/spring-boot-project"
```

---

## ❌ Uninstallation

### **PWA:**
- **Chrome:** Settings → Apps → ChatGPT Clone → Uninstall
- **Edge:** Settings → Apps → Manage apps → ChatGPT Clone → Uninstall
- **Safari:** Remove from Applications folder

### **Desktop Shortcut:**
```bash
./create-desktop-app.sh
# Choose option 2 (Uninstall)
```

### **Manual Cleanup:**
```bash
rm -f $HOME/.local/bin/chatgpt-clone
rm -f $HOME/.local/share/applications/chatgpt-clone.desktop
rm -f $HOME/.local/share/icons/chatgpt-clone.png
```

---

## 🎯 Recommended Setup

1. **Install PWA** for the best experience
2. **Keep the server running** in the background
3. **Pin to taskbar/dock** for quick access
4. **Enable notifications** (if prompted)

Your ChatGPT Clone is now a full desktop application! 🎉

---

## 📱 Mobile Support

The app also works great on mobile:
- **iOS:** Safari → Share → Add to Home Screen
- **Android:** Chrome → Menu → Add to Home Screen

---

**Need help?** Check the console output or create an issue with your system details.
