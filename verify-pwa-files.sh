#!/bin/bash

echo "🔍 PWA Files Verification"
echo "========================"

cd /Users/sb/Documents/Codes/ai/spring/spring-boot/src/main/resources/static

echo "📂 Checking static files..."

files_to_check=(
    "favicon.ico"
    "apple-touch-icon.png"
    "apple-touch-icon-precomposed.png"
    "apple-touch-icon-120x120.png"
    "apple-touch-icon-152x152.png"
    "apple-touch-icon-167x167.png"
    "apple-touch-icon-180x180.png"
    "manifest.json"
    "sw.js"
    "offline.html"
    "pwa-debug.html"
)

missing_files=0

for file in "${files_to_check[@]}"; do
    if [ -f "$file" ]; then
        size=$(ls -lh "$file" | awk '{print $5}')
        echo "✅ $file ($size)"
    else
        echo "❌ $file (MISSING)"
        ((missing_files++))
    fi
done

echo ""
echo "📊 Summary:"
if [ $missing_files -eq 0 ]; then
    echo "✅ All PWA files are present!"
    echo ""
    echo "🌐 Test URLs:"
    echo "   http://localhost:8080"
    echo "   http://localhost:8080/pwa-debug.html"
    echo ""
    echo "🔧 iOS Safari will no longer show 404 errors for:"
    echo "   - apple-touch-icon.png"
    echo "   - apple-touch-icon-precomposed.png"
else
    echo "⚠️  $missing_files file(s) are missing!"
    echo "Run ./create-apple-icons.sh to create missing icons."
fi

echo ""
echo "📱 Next steps:"
echo "1. Run: ./fix-ios-pwa.sh (complete fix)"
echo "2. Test PWA install in Chrome/Edge"
echo "3. Test on iOS Safari (no more 404 errors)"
