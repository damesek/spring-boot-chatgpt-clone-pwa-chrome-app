// 🚀 Advanced Utility Functions for ChatGPT Clone
// Extra functionality and helper utilities

/**
 * 🎯 Performance Monitor - Track app performance
 */
class PerformanceMonitor {
    constructor() {
        this.metrics = {};
        this.observers = new Map();
        this.init();
    }
    
    init() {
        this.setupPerformanceObserver();
        this.trackPageLoad();
        this.trackInteractions();
    }
    
    setupPerformanceObserver() {
        if ('PerformanceObserver' in window) {
            const observer = new PerformanceObserver((list) => {
                for (const entry of list.getEntries()) {
                    this.recordMetric(entry.name, entry.duration);
                }
            });
            
            observer.observe({ entryTypes: ['measure', 'navigation'] });
        }
    }
    
    trackPageLoad() {
        window.addEventListener('load', () => {
            setTimeout(() => {
                const perfData = performance.getEntriesByType('navigation')[0];
                if (perfData) {
                    this.metrics.pageLoad = {
                        dns: perfData.domainLookupEnd - perfData.domainLookupStart,
                        connection: perfData.connectEnd - perfData.connectStart,
                        response: perfData.responseEnd - perfData.requestStart,
                        dom: perfData.domContentLoadedEventEnd - perfData.domContentLoadedEventStart,
                        load: perfData.loadEventEnd - perfData.loadEventStart,
                        total: perfData.loadEventEnd - perfData.navigationStart
                    };
                    
                    console.log('📊 Performance Metrics:', this.metrics.pageLoad);
                }
            }, 0);
        });
    }
    
    trackInteractions() {
        const interactionTypes = ['click', 'keydown', 'touchstart'];
        
        interactionTypes.forEach(type => {
            document.addEventListener(type, (e) => {
                const startTime = performance.now();
                
                requestAnimationFrame(() => {
                    const endTime = performance.now();
                    const duration = endTime - startTime;
                    
                    if (duration > 16) { // Log slow interactions (>16ms)
                        console.warn(`⚠️ Slow ${type} interaction: ${duration.toFixed(2)}ms`);
                    }
                });
            });
        });
    }
    
    recordMetric(name, value) {
        if (!this.metrics[name]) {
            this.metrics[name] = [];
        }
        this.metrics[name].push({
            value,
            timestamp: Date.now()
        });
    }
    
    getMetrics() {
        return this.metrics;
    }
    
    clearMetrics() {
        this.metrics = {};
    }
}

/**
 * 🔄 State Manager - Simple state management
 */
class StateManager {
    constructor() {
        this.state = {};
        this.listeners = new Map();
        this.history = [];
        this.maxHistory = 50;
    }
    
    setState(key, value) {
        const oldValue = this.state[key];
        this.state[key] = value;
        
        // Add to history
        this.history.push({
            key,
            oldValue,
            newValue: value,
            timestamp: Date.now()
        });
        
        // Limit history size
        if (this.history.length > this.maxHistory) {
            this.history.shift();
        }
        
        // Notify listeners
        this.notifyListeners(key, value, oldValue);
        
        // Save to localStorage for persistence
        this.persistState();
    }
    
    getState(key) {
        return this.state[key];
    }
    
    subscribe(key, callback) {
        if (!this.listeners.has(key)) {
            this.listeners.set(key, []);
        }
        this.listeners.get(key).push(callback);
        
        // Return unsubscribe function
        return () => {
            const listeners = this.listeners.get(key);
            if (listeners) {
                const index = listeners.indexOf(callback);
                if (index > -1) {
                    listeners.splice(index, 1);
                }
            }
        };
    }
    
    notifyListeners(key, value, oldValue) {
        const listeners = this.listeners.get(key);
        if (listeners) {
            listeners.forEach(callback => {
                try {
                    callback(value, oldValue);
                } catch (error) {
                    console.error('Error in state listener:', error);
                }
            });
        }
    }
    
    persistState() {
        try {
            localStorage.setItem('app-state', JSON.stringify(this.state));
        } catch (error) {
            console.warn('Failed to persist state:', error);
        }
    }
    
    loadState() {
        try {
            const savedState = localStorage.getItem('app-state');
            if (savedState) {
                this.state = JSON.parse(savedState);
            }
        } catch (error) {
            console.warn('Failed to load state:', error);
            this.state = {};
        }
    }
    
    getHistory() {
        return this.history;
    }
    
    clearHistory() {
        this.history = [];
    }
}

/**
 * 🎨 Animation Controller - Advanced animation management
 */
class AnimationController {
    constructor() {
        this.animations = new Map();
        this.observers = new Map();
        this.init();
    }
    
    init() {
        this.setupIntersectionObserver();
        this.setupReducedMotionSupport();
    }
    
    setupIntersectionObserver() {
        if ('IntersectionObserver' in window) {
            const observer = new IntersectionObserver((entries) => {
                entries.forEach(entry => {
                    if (entry.isIntersecting) {
                        this.triggerAnimation(entry.target);
                    }
                });
            }, {
                threshold: 0.1,
                rootMargin: '50px'
            });
            
            this.intersectionObserver = observer;
        }
    }
    
    setupReducedMotionSupport() {
        this.prefersReducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
        
        // Listen for changes
        window.matchMedia('(prefers-reduced-motion: reduce)').addEventListener('change', (e) => {
            this.prefersReducedMotion = e.matches;
        });
    }
    
    observeElement(element, animationConfig) {
        if (this.intersectionObserver) {
            this.intersectionObserver.observe(element);
            this.observers.set(element, animationConfig);
        }
    }
    
    triggerAnimation(element) {
        const config = this.observers.get(element);
        if (config && !this.prefersReducedMotion) {
            this.animate(element, config);
        } else if (this.prefersReducedMotion) {
            // Apply instant state for reduced motion
            element.style.opacity = '1';
            element.style.transform = 'none';
        }
    }
    
    animate(element, config) {
        const {
            duration = 600,
            delay = 0,
            easing = 'cubic-bezier(0.16, 1, 0.3, 1)',
            from = {},
            to = {},
            onComplete
        } = config;
        
        // Apply initial state
        Object.assign(element.style, from);
        
        // Start animation after delay
        setTimeout(() => {
            element.style.transition = `all ${duration}ms ${easing}`;
            Object.assign(element.style, to);
            
            // Handle completion
            if (onComplete) {
                setTimeout(onComplete, duration);
            }
        }, delay);
    }
    
    // Stagger animations for multiple elements
    staggerAnimation(elements, config, staggerDelay = 100) {
        elements.forEach((element, index) => {
            const elementConfig = {
                ...config,
                delay: (config.delay || 0) + (index * staggerDelay)
            };
            this.observeElement(element, elementConfig);
        });
    }
    
    // Create custom keyframe animations
    createKeyframeAnimation(name, keyframes) {
        const style = document.createElement('style');
        const keyframeRules = Object.entries(keyframes)
            .map(([percent, rules]) => {
                const ruleString = Object.entries(rules)
                    .map(([prop, value]) => `${prop}: ${value}`)
                    .join('; ');
                return `${percent} { ${ruleString} }`;
            })
            .join('\n  ');
        
        style.textContent = `
            @keyframes ${name} {
                ${keyframeRules}
            }
        `;
        
        document.head.appendChild(style);
        return name;
    }
    
    // Cleanup
    destroy() {
        if (this.intersectionObserver) {
            this.intersectionObserver.disconnect();
        }
        this.animations.clear();
        this.observers.clear();
    }
}

/**
 * 📱 Device Detection & Responsive Utilities
 */
class DeviceDetector {
    constructor() {
        this.device = this.detectDevice();
        this.capabilities = this.detectCapabilities();
        this.init();
    }
    
    init() {
        this.addDeviceClasses();
        this.setupOrientationChange();
        this.setupConnectionMonitoring();
    }
    
    detectDevice() {
        const ua = navigator.userAgent;
        const device = {
            isMobile: /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(ua),
            isTablet: /iPad|Android/i.test(ua) && !/Mobile/i.test(ua),
            isDesktop: !/Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(ua),
            isIOS: /iPad|iPhone|iPod/.test(ua),
            isAndroid: /Android/.test(ua),
            isSafari: /Safari/.test(ua) && !/Chrome/.test(ua),
            isChrome: /Chrome/.test(ua),
            isFirefox: /Firefox/.test(ua),
            isEdge: /Edge/.test(ua)
        };
        
        return device;
    }
    
    detectCapabilities() {
        return {
            hasTouch: 'ontouchstart' in window,
            hasBattery: 'getBattery' in navigator,
            hasGeolocation: 'geolocation' in navigator,
            hasCamera: 'mediaDevices' in navigator,
            hasServiceWorker: 'serviceWorker' in navigator,
            hasWebGL: this.hasWebGL(),
            hasWebAssembly: typeof WebAssembly === 'object',
            supportsIntersectionObserver: 'IntersectionObserver' in window,
            supportsResizeObserver: 'ResizeObserver' in window,
            supportsWebRTC: 'RTCPeerConnection' in window,
            maxTouchPoints: navigator.maxTouchPoints || 0
        };
    }
    
    hasWebGL() {
        try {
            const canvas = document.createElement('canvas');
            return !!(canvas.getContext('webgl') || canvas.getContext('experimental-webgl'));
        } catch (e) {
            return false;
        }
    }
    
    addDeviceClasses() {
        const classes = [];
        
        if (this.device.isMobile) classes.push('device-mobile');
        if (this.device.isTablet) classes.push('device-tablet');
        if (this.device.isDesktop) classes.push('device-desktop');
        if (this.capabilities.hasTouch) classes.push('has-touch');
        if (this.device.isIOS) classes.push('device-ios');
        if (this.device.isAndroid) classes.push('device-android');
        
        document.documentElement.classList.add(...classes);
    }
    
    setupOrientationChange() {
        if ('orientation' in screen) {
            screen.orientation.addEventListener('change', () => {
                this.handleOrientationChange();
            });
        } else {
            window.addEventListener('orientationchange', () => {
                this.handleOrientationChange();
            });
        }
    }
    
    handleOrientationChange() {
        // Trigger custom event
        window.dispatchEvent(new CustomEvent('deviceOrientationChange', {
            detail: {
                orientation: screen.orientation?.angle || window.orientation,
                isPortrait: window.innerHeight > window.innerWidth
            }
        }));
    }
    
    setupConnectionMonitoring() {
        if ('connection' in navigator) {
            const connection = navigator.connection;
            
            const updateConnectionInfo = () => {
                document.documentElement.setAttribute('data-connection', connection.effectiveType);
                document.documentElement.setAttribute('data-save-data', connection.saveData);
            };
            
            connection.addEventListener('change', updateConnectionInfo);
            updateConnectionInfo();
        }
    }
    
    getDeviceInfo() {
        return {
            device: this.device,
            capabilities: this.capabilities,
            viewport: {
                width: window.innerWidth,
                height: window.innerHeight,
                ratio: window.devicePixelRatio
            },
            connection: navigator.connection ? {
                effectiveType: navigator.connection.effectiveType,
                downlink: navigator.connection.downlink,
                saveData: navigator.connection.saveData
            } : null
        };
    }
}

/**
 * 🎯 Focus Management - Enhanced accessibility
 */
class FocusManager {
    constructor() {
        this.focusHistory = [];
        this.trapStack = [];
        this.init();
    }
    
    init() {
        this.setupKeyboardNavigation();
        this.setupFocusTrapping();
        this.addFocusIndicators();
    }
    
    setupKeyboardNavigation() {
        document.addEventListener('keydown', (e) => {
            // Track focus for restoration
            if (e.key === 'Tab') {
                this.trackFocus();
            }
            
            // Escape key handling
            if (e.key === 'Escape') {
                this.handleEscape();
            }
        });
        
        // Add visible focus for keyboard users
        document.addEventListener('keydown', () => {
            document.body.classList.add('keyboard-navigation');
        });
        
        document.addEventListener('mousedown', () => {
            document.body.classList.remove('keyboard-navigation');
        });
    }
    
    trackFocus() {
        const activeElement = document.activeElement;
        if (activeElement && activeElement !== document.body) {
            this.focusHistory.push(activeElement);
            
            // Limit history size
            if (this.focusHistory.length > 10) {
                this.focusHistory.shift();
            }
        }
    }
    
    restoreFocus() {
        if (this.focusHistory.length > 0) {
            const lastFocused = this.focusHistory.pop();
            if (lastFocused && document.contains(lastFocused)) {
                lastFocused.focus();
                return true;
            }
        }
        return false;
    }
    
    trapFocus(container) {
        const focusableElements = this.getFocusableElements(container);
        
        if (focusableElements.length === 0) return;
        
        const firstElement = focusableElements[0];
        const lastElement = focusableElements[focusableElements.length - 1];
        
        const trapHandler = (e) => {
            if (e.key === 'Tab') {
                if (e.shiftKey) {
                    if (document.activeElement === firstElement) {
                        e.preventDefault();
                        lastElement.focus();
                    }
                } else {
                    if (document.activeElement === lastElement) {
                        e.preventDefault();
                        firstElement.focus();
                    }
                }
            }
        };
        
        container.addEventListener('keydown', trapHandler);
        this.trapStack.push({ container, handler: trapHandler });
        
        // Focus first element
        firstElement.focus();
        
        return () => this.releaseFocusTrap(container);
    }
    
    releaseFocusTrap(container) {
        const trapIndex = this.trapStack.findIndex(trap => trap.container === container);
        if (trapIndex > -1) {
            const trap = this.trapStack[trapIndex];
            container.removeEventListener('keydown', trap.handler);
            this.trapStack.splice(trapIndex, 1);
        }
    }
    
    getFocusableElements(container) {
        const focusableSelectors = [
            'button:not([disabled])',
            'input:not([disabled])',
            'select:not([disabled])',
            'textarea:not([disabled])',
            'a[href]',
            '[tabindex]:not([tabindex="-1"])',
            '[contenteditable="true"]'
        ];
        
        return Array.from(container.querySelectorAll(focusableSelectors.join(', ')))
            .filter(el => this.isVisible(el));
    }
    
    isVisible(element) {
        const style = window.getComputedStyle(element);
        return style.display !== 'none' && 
               style.visibility !== 'hidden' && 
               style.opacity !== '0';
    }
    
    handleEscape() {
        // Close topmost modal or trapped focus
        if (this.trapStack.length > 0) {
            const topTrap = this.trapStack[this.trapStack.length - 1];
            const closeButton = topTrap.container.querySelector('[data-close], .close, .modal-close');
            if (closeButton) {
                closeButton.click();
            }
        }
    }
    
    addFocusIndicators() {
        const style = document.createElement('style');
        style.textContent = `
            .keyboard-navigation *:focus {
                outline: 2px solid #3b82f6 !important;
                outline-offset: 2px !important;
            }
            
            .focus-trap {
                position: relative;
            }
            
            .focus-trap::before {
                content: '';
                position: absolute;
                top: -2px;
                left: -2px;
                right: -2px;
                bottom: -2px;
                border: 2px solid #3b82f6;
                border-radius: inherit;
                pointer-events: none;
                opacity: 0;
                transition: opacity 0.2s ease;
            }
            
            .focus-trap:focus-within::before {
                opacity: 1;
            }
        `;
        document.head.appendChild(style);
    }
}

/**
 * 🔄 Cache Manager - Intelligent caching system
 */
class CacheManager {
    constructor() {
        this.cache = new Map();
        this.config = {
            maxSize: 50,
            defaultTTL: 5 * 60 * 1000, // 5 minutes
            cleanupInterval: 30 * 1000 // 30 seconds
        };
        this.init();
    }
    
    init() {
        this.startCleanupTimer();
        this.setupStorageListener();
    }
    
    set(key, value, ttl = this.config.defaultTTL) {
        // Remove oldest entries if cache is full
        if (this.cache.size >= this.config.maxSize) {
            const firstKey = this.cache.keys().next().value;
            this.cache.delete(firstKey);
        }
        
        this.cache.set(key, {
            value,
            timestamp: Date.now(),
            ttl,
            hits: 0
        });
    }
    
    get(key) {
        const item = this.cache.get(key);
        
        if (!item) return null;
        
        // Check if expired
        if (Date.now() - item.timestamp > item.ttl) {
            this.cache.delete(key);
            return null;
        }
        
        // Update hit counter
        item.hits++;
        
        return item.value;
    }
    
    has(key) {
        return this.get(key) !== null;
    }
    
    delete(key) {
        return this.cache.delete(key);
    }
    
    clear() {
        this.cache.clear();
    }
    
    startCleanupTimer() {
        setInterval(() => {
            this.cleanup();
        }, this.config.cleanupInterval);
    }
    
    cleanup() {
        const now = Date.now();
        for (const [key, item] of this.cache.entries()) {
            if (now - item.timestamp > item.ttl) {
                this.cache.delete(key);
            }
        }
    }
    
    setupStorageListener() {
        // Clean cache when storage is low
        if ('storage' in navigator && 'estimate' in navigator.storage) {
            navigator.storage.estimate().then(estimate => {
                const usagePercent = (estimate.usage / estimate.quota) * 100;
                if (usagePercent > 80) {
                    this.clear();
                }
            });
        }
    }
    
    getStats() {
        let totalHits = 0;
        let totalSize = 0;
        
        for (const item of this.cache.values()) {
            totalHits += item.hits;
            totalSize += JSON.stringify(item.value).length;
        }
        
        return {
            size: this.cache.size,
            totalHits,
            totalSize,
            hitRate: totalHits / this.cache.size || 0
        };
    }
}

/**
 * 🎮 Gesture Handler - Touch and gesture support
 */
class GestureHandler {
    constructor() {
        this.gestures = new Map();
        this.activeGestures = new Set();
        this.init();
    }
    
    init() {
        this.setupTouchHandlers();
        this.setupMouseHandlers();
        this.setupKeyboardHandlers();
    }
    
    setupTouchHandlers() {
        let startTouch = null;
        let startTime = null;
        
        document.addEventListener('touchstart', (e) => {
            startTouch = e.touches[0];
            startTime = Date.now();
        }, { passive: true });
        
        document.addEventListener('touchend', (e) => {
            if (!startTouch || !startTime) return;
            
            const endTouch = e.changedTouches[0];
            const deltaX = endTouch.clientX - startTouch.clientX;
            const deltaY = endTouch.clientY - startTouch.clientY;
            const deltaTime = Date.now() - startTime;
            const distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
            
            // Detect swipe gestures
            if (distance > 50 && deltaTime < 300) {
                const direction = this.getSwipeDirection(deltaX, deltaY);
                this.triggerGesture('swipe', { direction, distance, deltaTime });
            }
            
            // Detect tap gestures
            if (distance < 10 && deltaTime < 200) {
                this.triggerGesture('tap', { x: endTouch.clientX, y: endTouch.clientY });
            }
            
            startTouch = null;
            startTime = null;
        }, { passive: true });
    }
    
    getSwipeDirection(deltaX, deltaY) {
        const absDeltaX = Math.abs(deltaX);
        const absDeltaY = Math.abs(deltaY);
        
        if (absDeltaX > absDeltaY) {
            return deltaX > 0 ? 'right' : 'left';
        } else {
            return deltaY > 0 ? 'down' : 'up';
        }
    }
    
    setupMouseHandlers() {
        let isMouseDown = false;
        let startPos = null;
        
        document.addEventListener('mousedown', (e) => {
            isMouseDown = true;
            startPos = { x: e.clientX, y: e.clientY };
        });
        
        document.addEventListener('mousemove', (e) => {
            if (isMouseDown && startPos) {
                const deltaX = e.clientX - startPos.x;
                const deltaY = e.clientY - startPos.y;
                this.triggerGesture('drag', { deltaX, deltaY, startPos, currentPos: { x: e.clientX, y: e.clientY } });
            }
        });
        
        document.addEventListener('mouseup', () => {
            isMouseDown = false;
            startPos = null;
        });
    }
    
    setupKeyboardHandlers() {
        let keySequence = [];
        let sequenceTimer = null;
        
        document.addEventListener('keydown', (e) => {
            keySequence.push(e.key);
            
            // Clear sequence after delay
            clearTimeout(sequenceTimer);
            sequenceTimer = setTimeout(() => {
                keySequence = [];
            }, 1000);
            
            // Check for key combinations
            this.checkKeySequences(keySequence);
        });
    }
    
    checkKeySequences(sequence) {
        const sequenceString = sequence.join('');
        
        // Konami code
        if (sequenceString.includes('ArrowUpArrowUpArrowDownArrowDownArrowLeftArrowRightArrowLeftArrowRightba')) {
            this.triggerGesture('konami', {});
        }
    }
    
    registerGesture(name, callback) {
        if (!this.gestures.has(name)) {
            this.gestures.set(name, []);
        }
        this.gestures.get(name).push(callback);
    }
    
    unregisterGesture(name, callback) {
        const callbacks = this.gestures.get(name);
        if (callbacks) {
            const index = callbacks.indexOf(callback);
            if (index > -1) {
                callbacks.splice(index, 1);
            }
        }
    }
    
    triggerGesture(name, data) {
        const callbacks = this.gestures.get(name);
        if (callbacks) {
            callbacks.forEach(callback => {
                try {
                    callback(data);
                } catch (error) {
                    console.error(`Error in gesture handler for ${name}:`, error);
                }
            });
        }
        
        // Dispatch custom event
        window.dispatchEvent(new CustomEvent(`gesture:${name}`, { detail: data }));
    }
}

// 🚀 Initialize All Utilities
class UtilityManager {
    constructor() {
        this.performance = new PerformanceMonitor();
        this.state = new StateManager();
        this.animation = new AnimationController();
        this.device = new DeviceDetector();
        this.focus = new FocusManager();
        this.cache = new CacheManager();
        this.gesture = new GestureHandler();
        
        this.init();
    }
    
    init() {
        // Load saved state
        this.state.loadState();
        
        // Setup global utilities
        this.setupGlobalMethods();
        this.setupEventListeners();
        
        console.log('🛠️ All utilities initialized successfully!');
    }
    
    setupGlobalMethods() {
        // Make utilities globally available
        window.utils = {
            performance: this.performance,
            state: this.state,
            animation: this.animation,
            device: this.device,
            focus: this.focus,
            cache: this.cache,
            gesture: this.gesture
        };
        
        // Convenience methods
        window.setState = (key, value) => this.state.setState(key, value);
        window.getState = (key) => this.state.getState(key);
        window.subscribe = (key, callback) => this.state.subscribe(key, callback);
    }
    
    setupEventListeners() {
        // Global error handling
        window.addEventListener('error', (e) => {
            this.performance.recordMetric('error', {
                message: e.message,
                filename: e.filename,
                lineno: e.lineno,
                timestamp: Date.now()
            });
        });
        
        // Visibility change handling
        document.addEventListener('visibilitychange', () => {
            if (document.hidden) {
                this.state.setState('app.lastHidden', Date.now());
            } else {
                this.state.setState('app.lastVisible', Date.now());
            }
        });
        
        // Online/offline status
        window.addEventListener('online', () => {
            this.state.setState('app.online', true);
        });
        
        window.addEventListener('offline', () => {
            this.state.setState('app.online', false);
        });
    }
    
    getSystemInfo() {
        return {
            device: this.device.getDeviceInfo(),
            performance: this.performance.getMetrics(),
            cache: this.cache.getStats(),
            state: this.state.getHistory().slice(-10), // Last 10 state changes
            timestamp: Date.now()
        };
    }
    
    cleanup() {
        this.animation.destroy();
        this.cache.clear();
        this.state.clearHistory();
        this.performance.clearMetrics();
    }
}

// Auto-initialize when DOM is ready
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', () => {
        window.utilityManager = new UtilityManager();
    });
} else {
    window.utilityManager = new UtilityManager();
}

// Export for module systems
if (typeof module !== 'undefined' && module.exports) {
    module.exports = {
        PerformanceMonitor,
        StateManager,
        AnimationController,
        DeviceDetector,
        FocusManager,
        CacheManager,
        GestureHandler,
        UtilityManager
    };
}

console.log('🚀 Advanced Utility Functions loaded successfully!');
