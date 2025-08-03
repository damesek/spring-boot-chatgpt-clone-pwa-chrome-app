# 🚀 Spring Boot Java ChatGPT Clone - Modern PWA AI-Powered Chat Interface
## Chrome application demo, test

I inspired during IBM Generative AI for Java and Spring Development course. That was a long journey.
The project not perfect, but it was a good playground.

A modern, responsive, and feature-rich ChatGPT clone built with **Spring Boot**, **Spring AI**, and **Tailwind CSS**. Experience the future of conversational AI with offline support, PWA capabilities, and stunning animations.

[![Java](https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=java&logoColor=white)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.0+-6DB33F?style=for-the-badge&logo=spring&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-Latest-6DB33F?style=for-the-badge&logo=spring&logoColor=white)](https://spring.io/projects/spring-ai)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind%20CSS-3.0+-38B2AC?style=for-the-badge&logo=tailwind-css&logoColor=white)](https://tailwindcss.com/)
[![PWA](https://img.shields.io/badge/PWA-Ready-5A0FC8?style=for-the-badge&logo=pwa&logoColor=white)](https://web.dev/progressive-web-apps/)

## ✨ Features

### 🎨 **Modern UI/UX**
- **Tailwind CSS** with custom animations and glass morphism effects
- **Dark/Light theme** with smooth transitions
- **Responsive Design** - Perfect on desktop, tablet, and mobile
- **Accessibility-first** with keyboard navigation and screen reader support
- **Beautiful animations** - Fade, slide, bounce, and custom keyframe animations

### 🚀 **Progressive Web App (PWA)**
- **Offline Support** - Works without internet connection
- **Installable** - Add to home screen on mobile/desktop
- **Service Worker** - Advanced caching strategies
- **Background Sync** - Sync messages when connection is restored
- **Push Notifications** - Real-time chat notifications

### 🤖 **AI-Powered**
- **OpenAI Integration** - GPT-3.5-turbo and GPT-4 support
- **Multiple Conversations** - Manage multiple chat sessions
- **Message History** - Persistent conversation storage
- **Smart Caching** - Fast response times with intelligent caching
- **Typing Indicators** - Beautiful typing animations

### 📱 **Mobile-First Design**
- **Touch Gestures** - Swipe, tap, and gesture support
- **Mobile Optimized** - Native app-like experience
- **Responsive Layout** - Adapts to any screen size
- **Performance Optimized** - Fast loading and smooth scrolling

### 🛠️ **Developer Experience**
- **Modern Architecture** - Clean, maintainable codebase
- **Comprehensive Logging** - Detailed application monitoring
- **Error Handling** - Graceful error management
- **API Documentation** - RESTful API with clear endpoints
- **Health Checks** - System monitoring and diagnostics

## 🚀 Quick Start

### Prerequisites
- **Java 17+**
- **Maven 3.6+**
- **OpenAI API Key**
- **PostgreSQL** (optional, H2 included for development)

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/chatgpt-clone.git
cd chatgpt-clone
```

### 2. Environment Setup
Create a `.env` file in the root directory:
```env
# OpenAI Configuration
OPENAI_API_KEY=your_openai_api_key_here

# Database Configuration (optional)
DATABASE_URL=jdbc:postgresql://localhost:5432/yourdb
DATABASE_USERNAME=yourusername
DATABASE_PASSWORD=yourpassword

# Application Configuration
SPRING_PROFILES_ACTIVE=dev
```

### 3. Run the Application
```bash
# Using Maven
./mvnw spring-boot:run

# Or with specific profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### 4. Access the Application
- **Web Interface**: http://localhost:8080
- **AI Test**: http://localhost:8080/test-ai
- **Health Check**: http://localhost:8080/health/detailed
- **Configuration**: http://localhost:8080/debug/config

## 📱 PWA Installation

### Desktop (Chrome/Edge)
1. Visit the application in your browser
2. Look for the "Install" button in the address bar
3. Click "Install" to add to your desktop

### Mobile (iOS/Android)
1. Open the app in Safari (iOS) or Chrome (Android)
2. Tap the "Share" button
3. Select "Add to Home Screen"

## 🎨 UI Showcase

### 🏠 **Home Page**
- **Modern Landing** with animated gradients and floating elements
- **Chat History** with beautiful card layouts and hover effects
- **Quick Actions** with sample prompts and instant chat creation
- **Performance Stats** showing conversation count and system status

### 💬 **Chat Interface** 
- **Message Bubbles** with glass morphism and shimmer effects
- **Typing Animation** with realistic typing indicators
- **Code Highlighting** with syntax highlighting for code blocks
- **Message Actions** - Copy, regenerate, and message info
- **Sidebar Navigation** with smooth animations and search

### 📱 **Mobile Experience**
- **Native Feel** with smooth touch interactions
- **Gesture Support** - Swipe to navigate and refresh
- **Optimized Keyboard** with smart input handling
- **Offline Mode** with cached conversations and beautiful offline page

## 🛠️ Architecture

### Backend (Spring Boot)
```
src/main/java/com/ai/springboot/
├── config/          # Configuration classes
├── controller/      # REST controllers and web endpoints
├── dto/            # Data transfer objects
├── entity/         # JPA entities
├── repository/     # Data access layer
├── service/        # Business logic
└── exception/      # Custom exceptions and handlers
```

### Frontend (Modern Web)
```
src/main/resources/
├── static/
│   ├── css/        # Enhanced CSS with Tailwind utilities
│   ├── js/         # Modern JavaScript with ES6+
│   ├── sw.js       # Service Worker for PWA
│   └── manifest.json # PWA manifest
└── templates/      # Thymeleaf templates with modern UI
    ├── layout/     # Base templates and layouts
    ├── index.html  # Home page with fancy animations
    ├── chat.html   # Chat interface with advanced features
    └── offline.html # Offline support page
```

### Key Technologies
- **Backend**: Spring Boot 3.0+, Spring AI, JPA/Hibernate, PostgreSQL/H2
- **Frontend**: Tailwind CSS, Vanilla JavaScript ES6+, Service Workers
- **PWA**: Web App Manifest, Service Worker, Background Sync
- **UI/UX**: Glass Morphism, CSS Animations, Responsive Design
- **Performance**: Advanced Caching, Lazy Loading, Code Splitting

## 🔧 Configuration

### Application Properties
```properties
# AI Configuration
spring.ai.openai.api-key=${OPENAI_API_KEY}
spring.ai.openai.chat.options.model=gpt-3.5-turbo
spring.ai.openai.chat.options.temperature=0.7

# Database Configuration  
spring.datasource.url=${DATABASE_URL:jdbc:h2:mem:testdb}
spring.jpa.hibernate.ddl-auto=update

# Application Settings
app.name=ChatGPT Clone
app.version=1.0.0
app.build.timestamp=@timestamp@
```

### Environment Profiles
- **`dev`** - Development with H2 database and enhanced logging
- **`prod`** - Production with PostgreSQL and optimized settings
- **`h2`** - H2 in-memory database for testing

## 📊 API Endpoints

### Web Endpoints
- `GET /` - Home page with chat list
- `GET /chat/{id}` - Chat interface
- `GET /offline` - Offline support page

### REST API
- `GET /api/chats` - List all chats
- `POST /api/chats` - Create new chat
- `GET /api/chats/{id}` - Get chat details
- `PUT /api/chats/{id}` - Update chat
- `DELETE /api/chats/{id}` - Delete chat
- `GET /api/chats/{id}/messages` - Get chat messages
- `POST /api/chats/{id}/messages` - Send message

### System Endpoints
- `GET /health/detailed` - Detailed health check
- `GET /debug/config` - Configuration status
- `GET /test-ai` - AI service test
- `GET /manifest.json` - PWA manifest
- `GET /sw.js` - Service Worker
- `GET /sitemap.xml` - SEO sitemap
- `GET /robots.txt` - Search engine robots file

## 🎨 Customization

### Themes and Styling
The application uses Tailwind CSS with custom configurations:

```javascript
// Tailwind Config Extensions
theme: {
  extend: {
    colors: {
      'chat-bg': '#0f172a',
      'chat-sidebar': '#1e293b',
      'glass': {
        'light': 'rgba(255, 255, 255, 0.1)',
        'strong': 'rgba(255, 255, 255, 0.2)'
      }
    },
    animation: {
      'fade-in': 'fadeIn 0.6s ease-out',
      'message-appear': 'messageAppear 0.6s cubic-bezier(0.16, 1, 0.3, 1)',
      'typing-dots': 'typingDots 1.4s infinite ease-in-out'
    }
  }
}
```

### Adding Custom Animations
```css
@keyframes customAnimation {
  0% { transform: translateY(20px); opacity: 0; }
  100% { transform: translateY(0); opacity: 1; }
}

.animate-custom {
  animation: customAnimation 0.5s ease-out;
}
```

## 🚀 Performance Optimizations

### Frontend Optimizations
- **Lazy Loading** - Images and components loaded on demand
- **Code Splitting** - JavaScript modules loaded when needed
- **Service Worker Caching** - Aggressive caching for static assets
- **Image Optimization** - WebP format with fallbacks
- **CSS Purging** - Unused CSS automatically removed

### Backend Optimizations
- **Database Indexing** - Optimized queries with proper indexes
- **Connection Pooling** - Efficient database connection management
- **Caching Strategy** - Redis/In-memory caching for frequent data
- **Async Processing** - Non-blocking operations for better throughput

## 📱 Mobile Features

### Touch Gestures
- **Swipe Left/Right** - Navigate between chats
- **Pull to Refresh** - Refresh chat list
- **Long Press** - Access context menus
- **Pinch to Zoom** - Zoom in/out on content

### Native-like Features
- **Splash Screen** - Beautiful loading screen
- **Status Bar** - Themed status bar colors
- **Navigation** - Native-style navigation patterns
- **Animations** - 60fps smooth animations

## 🛡️ Security Features

### Input Validation
- **XSS Protection** - All user inputs are sanitized
- **CSRF Protection** - Cross-site request forgery prevention
- **Rate Limiting** - API rate limiting to prevent abuse
- **Input Sanitization** - HTML and JavaScript injection prevention

### API Security
- **Authentication** - Secure API key management
- **HTTPS Enforcement** - Secure communication protocols
- **CORS Configuration** - Proper cross-origin resource sharing
- **Error Handling** - Secure error messages without sensitive data

## 🔧 Development

### Running in Development Mode
```bash
# Start with development profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Enable debug logging
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev -Dlogging.level.com.ai.springboot=DEBUG

# Start with H2 database
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

### Building for Production
```bash
# Build optimized JAR
./mvnw clean package -Pproduction

# Run production build
java -jar target/chatgpt-clone-1.0.0.jar --spring.profiles.active=prod
```

### Testing
```bash
# Run all tests
./mvnw test

# Run with coverage
./mvnw test jacoco:report

# Integration tests
./mvnw verify -Pintegration-test
```

## 📈 Monitoring and Analytics

### Health Monitoring
- **Application Health** - /health endpoint with detailed metrics
- **Database Health** - Connection pool and query performance
- **AI Service Health** - OpenAI API connectivity and response times
- **System Metrics** - Memory usage, CPU utilization, and uptime

### Performance Metrics
- **Response Times** - API endpoint response time tracking
- **Error Rates** - Application error monitoring and alerting
- **User Analytics** - Chat usage patterns and user engagement
- **Cache Hit Rates** - Caching efficiency monitoring

## 🤝 Contributing

We welcome contributions! Please see our [Contributing Guide](CONTRIBUTING.md) for details.

### Development Setup
1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Make your changes
4. Run tests (`./mvnw test`)
5. Commit your changes (`git commit -m 'Add amazing feature'`)
6. Push to the branch (`git push origin feature/amazing-feature`)
7. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- **Spring Team** - For the amazing Spring Boot and Spring AI frameworks
- **OpenAI** - For providing powerful AI models and APIs
- **Tailwind CSS** - For the incredible utility-first CSS framework
- **Community** - For contributions, feedback, and support

## 📞 Support

### Getting Help
- **Documentation** - Check our comprehensive docs
- **Issues** - Report bugs on GitHub Issues
- **Discussions** - Join community discussions
- **Email** - Contact us at support@chatgpt-clone.com

### Quick Links
- [📚 Documentation](https://docs.chatgpt-clone.com)
- [🐛 Report Bug](https://github.com/yourusername/chatgpt-clone/issues)
- [💡 Request Feature](https://github.com/yourusername/chatgpt-clone/issues)
- [💬 Discussions](https://github.com/yourusername/chatgpt-clone/discussions)

---

<div align="center">
  <p>Made with ❤️ by the ChatGPT Clone Team</p>
  <p>
    <a href="https://github.com/yourusername/chatgpt-clone">⭐ Star us on GitHub</a> •
    <a href="https://twitter.com/chatgptclone">🐦 Follow on Twitter</a> •
    <a href="https://chatgpt-clone.com">🌐 Visit Website</a>
  </p>
</div>
