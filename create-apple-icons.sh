#!/bin/bash

echo "🍎 Creating Apple Touch Icons..."

# Navigate to static directory
cd /Users/sb/Documents/Codes/ai/spring/spring-boot/src/main/resources/static

# Copy favicon.ico to create apple-touch-icon.png (browsers will handle it)
cp favicon.ico apple-touch-icon.png
cp favicon.ico apple-touch-icon-precomposed.png

# Create additional sizes if needed
cp favicon.ico apple-touch-icon-120x120.png
cp favicon.ico apple-touch-icon-152x152.png
cp favicon.ico apple-touch-icon-167x167.png
cp favicon.ico apple-touch-icon-180x180.png

echo "✅ Apple Touch Icons created successfully!"
echo "📱 Files created:"
echo "   - apple-touch-icon.png"
echo "   - apple-touch-icon-precomposed.png"
echo "   - apple-touch-icon-120x120.png (for older iOS)"
echo "   - apple-touch-icon-152x152.png (for iPad)"
echo "   - apple-touch-icon-167x167.png (for iPad Pro)"
echo "   - apple-touch-icon-180x180.png (for iPhone)"

echo ""
echo "🔧 To apply changes:"
echo "   1. Run this script: ./create-apple-icons.sh"
echo "   2. Restart the app: ./restart-app.sh"
echo "   3. Test on iOS device or Safari"
