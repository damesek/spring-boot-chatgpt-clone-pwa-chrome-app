#!/bin/bash

echo "🔄 Rebuilding and restarting ChatGPT Clone..."

# Navigate to project directory
cd /Users/sb/Documents/Codes/ai/spring/spring-boot

# Kill existing processes
echo "🛑 Stopping existing application..."
pkill -f "chatgpt-clone" || true
sleep 2

# Clean and build
echo "🧹 Cleaning and building JAR..."
./mvnw clean package -DskipTests -q

# Check if build was successful
if [ $? -eq 0 ]; then
    echo "✅ Build successful!"
    echo "🚀 Starting application..."
    
    # Start with PostgreSQL profile
    export SPRING_PROFILES_ACTIVE=postgres
    java -jar target/chatgpt-clone-0.0.1-SNAPSHOT.jar &
    
    echo "🌐 Application starting at: http://localhost:8080"
    echo "🔧 Debug config: http://localhost:8080/debug/config"
    echo "🤖 AI test: http://localhost:8080/test-ai"
    echo ""
    echo "Wait 10 seconds for full startup, then try accessing the PWA install button!"
    
else
    echo "❌ Build failed!"
    exit 1
fi
