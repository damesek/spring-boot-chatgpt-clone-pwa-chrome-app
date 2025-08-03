#!/bin/bash

echo "🔧 iOS PWA Icon Fix - Complete Solution"
echo "======================================="

# Navigate to project directory
cd /Users/sb/Documents/Codes/ai/spring/spring-boot

echo "1️⃣ Creating Apple Touch Icons..."
# Make script executable
chmod +x create-apple-icons.sh
# Run the icon creation script
./create-apple-icons.sh

echo ""
echo "2️⃣ Stopping existing application..."
pkill -f "chatgpt-clone" || true
sleep 2

echo ""
echo "3️⃣ Building application..."
./mvnw clean package -DskipTests -q

if [ $? -eq 0 ]; then
    echo "✅ Build successful!"
    
    echo ""
    echo "4️⃣ Starting application with PostgreSQL..."
    export SPRING_PROFILES_ACTIVE=postgres
    nohup java -jar target/chatgpt-clone-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
    
    echo ""
    echo "🚀 Application starting..."
    echo "📊 Logs: tail -f app.log"
    echo ""
    echo "🌐 URLs to test:"
    echo "   - Main app: http://localhost:8080"
    echo "   - PWA Debug: http://localhost:8080/pwa-debug.html"
    echo "   - Configuration: http://localhost:8080/debug/config"
    echo "   - AI Test: http://localhost:8080/test-ai"
    echo ""
    echo "📱 PWA Install Testing:"
    echo "   1. Wait 10 seconds for full startup"
    echo "   2. Open http://localhost:8080 in Chrome/Edge"
    echo "   3. Look for blue download icon (top-right)"
    echo "   4. F12 → Console for PWA debug info"
    echo "   5. If no install button: check PWA debug page"
    echo ""
    echo "🍎 iOS Testing:"
    echo "   - Safari will no longer show 404 errors for Apple icons"
    echo "   - Add to Home Screen should work properly"
    echo "   - Icons will display correctly on iOS devices"
    echo ""
    echo "⏱️  Startup complete in ~10 seconds..."
    
    # Wait and show a final status
    sleep 10
    echo ""
    echo "✅ Ready! Check the URLs above to test PWA functionality."
    
else
    echo "❌ Build failed! Check the error messages above."
    exit 1
fi
