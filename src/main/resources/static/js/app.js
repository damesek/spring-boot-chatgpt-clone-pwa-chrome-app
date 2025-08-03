// 🚀 Modern ChatGPT Clone - Main App JavaScript
// Fancy animations, smooth interactions, and enhanced UX

// Globális változók
let chats = [];
let isLoading = false;

// API URL-ek
const API_BASE = '/api/chats';

// DOM elemek
let chatList = null;

// Notification system
class NotificationManager {
    static show(message, type = 'info', duration = 3000) {
        // Create notification element
        const notification = document.createElement('div');
        notification.className = `fixed top-6 right-6 z-50 max-w-sm transform translate-x-full transition-transform duration-300 ease-out`;
        
        // Style based on type
        const styles = {
            success: 'bg-green-500/90 border-green-400 text-white',
            error: 'bg-red-500/90 border-red-400 text-white',
            info: 'bg-blue-500/90 border-blue-400 text-white',
            warning: 'bg-yellow-500/90 border-yellow-400 text-black'
        };
        
        notification.innerHTML = `
            <div class="backdrop-blur-md rounded-xl border ${styles[type]} px-4 py-3 shadow-xl">
                <div class="flex items-center space-x-3">
                    <i class="fas ${this.getIcon(type)} text-lg"></i>
                    <p class="font-medium">${message}</p>
                    <button onclick="this.parentElement.parentElement.parentElement.remove()" 
                            class="ml-auto hover:opacity-70 transition-opacity">
                        <i class="fas fa-times"></i>
                    </button>
                </div>
            </div>
        `;
        
        document.body.appendChild(notification);
        
        // Animate in
        setTimeout(() => {
            notification.classList.remove('translate-x-full');
        }, 100);
        
        // Auto remove
        setTimeout(() => {
            notification.classList.add('translate-x-full');
            setTimeout(() => notification.remove(), 300);
        }, duration);
    }
    
    static getIcon(type) {
        const icons = {
            success: 'fa-check-circle',
            error: 'fa-exclamation-circle',
            info: 'fa-info-circle',
            warning: 'fa-exclamation-triangle'
        };
        return icons[type] || icons.info;
    }
}

// Enhanced Loading Manager
class LoadingManager {
    static show(element, text = 'Loading...') {
        element.innerHTML = `
            <div class="flex items-center justify-center py-12 animate-fade-in">
                <div class="text-center">
                    <div class="relative">
                        <div class="w-12 h-12 border-4 border-blue-200 rounded-full animate-spin border-t-blue-600 mx-auto mb-4"></div>
                        <div class="absolute inset-0 w-12 h-12 border-2 border-purple-200 rounded-full animate-ping mx-auto opacity-20"></div>
                    </div>
                    <p class="text-gray-400 font-medium animate-pulse">${text}</p>
                </div>
            </div>
        `;
    }
    
    static hide(element, content) {
        element.classList.add('animate-fade-in');
        element.innerHTML = content;
    }
}

// PWA Installation Manager
class PWAInstaller {
    constructor() {
        this.installButton = document.getElementById('installButton');
        this.deferredPrompt = null;
        this.init();
    }
    
    init() {
        this.setupEventListeners();
        this.registerServiceWorker();
        this.checkInstalled();
    }
    
    setupEventListeners() {
        // Listen for beforeinstallprompt event
        window.addEventListener('beforeinstallprompt', (e) => {
            console.log('📦 PWA install prompt available');
            e.preventDefault();
            this.deferredPrompt = e;
            this.showInstallButton();
        });
        
        // Listen for app installed event
        window.addEventListener('appinstalled', () => {
            console.log('✅ PWA installed successfully');
            this.hideInstallButton();
            this.showInstallSuccess();
        });
        
        // Install button click
        if (this.installButton) {
            this.installButton.addEventListener('click', () => this.installApp());
        }
    }
    
    async registerServiceWorker() {
        if ('serviceWorker' in navigator) {
            try {
                const registration = await navigator.serviceWorker.register('/sw.js');
                console.log('✅ Service Worker registered:', registration);
                
                // Check for updates
                registration.addEventListener('updatefound', () => {
                    console.log('🔄 New version available');
                    this.showUpdateNotification();
                });
                
            } catch (error) {
                console.error('❌ Service Worker registration failed:', error);
            }
        } else {
            console.warn('⚠️ Service Worker not supported');
        }
    }
    
    checkInstalled() {
        // Check if app is already installed
        if (window.matchMedia('(display-mode: standalone)').matches || 
            window.navigator.standalone === true) {
            console.log('📱 App is running in standalone mode');
            this.hideInstallButton();
        }
    }
    
    showInstallButton() {
        if (this.installButton) {
            this.installButton.classList.remove('hidden');
            this.installButton.classList.add('animate-bounce-gentle');
            
            // Show install hint
            setTimeout(() => {
                this.showInstallHint();
            }, 2000);
        }
    }
    
    hideInstallButton() {
        if (this.installButton) {
            this.installButton.classList.add('hidden');
        }
    }
    
    async installApp() {
        if (!this.deferredPrompt) {
            console.warn('⚠️ No install prompt available');
            NotificationManager.show('Install not available. Try using Chrome or Edge.', 'warning');
            return;
        }
        
        try {
            // Show install prompt
            this.deferredPrompt.prompt();
            
            // Wait for user response
            const { outcome } = await this.deferredPrompt.userChoice;
            console.log('📋 Install outcome:', outcome);
            
            if (outcome === 'accepted') {
                console.log('🎉 User accepted install');
                NotificationManager.show('App installing...', 'success');
            } else {
                console.log('🙅 User dismissed install');
                NotificationManager.show('Install cancelled', 'info');
            }
            
            // Clear the prompt
            this.deferredPrompt = null;
            this.hideInstallButton();
            
        } catch (error) {
            console.error('❌ Install failed:', error);
            NotificationManager.show('Install failed. Please try again.', 'error');
        }
    }
    
    showInstallHint() {
        const hint = document.createElement('div');
        hint.className = 'fixed top-20 right-6 bg-blue-500/90 backdrop-blur-md text-white px-4 py-3 rounded-xl shadow-xl border border-blue-400/50 z-40 animate-slide-up max-w-xs';
        hint.innerHTML = `
            <div class="flex items-center space-x-3">
                <i class="fas fa-download text-blue-300"></i>
                <div>
                    <p class="font-medium text-sm">Install as Desktop App</p>
                    <p class="text-xs text-blue-200">Click to install for offline access</p>
                </div>
                <button onclick="this.parentElement.parentElement.remove()" class="ml-2 hover:opacity-70">
                    <i class="fas fa-times text-xs"></i>
                </button>
            </div>
        `;
        
        document.body.appendChild(hint);
        
        // Auto-remove after 8 seconds
        setTimeout(() => {
            if (hint.parentElement) {
                hint.style.opacity = '0';
                hint.style.transform = 'translateX(100%)';
                setTimeout(() => hint.remove(), 300);
            }
        }, 8000);
    }
    
    showInstallSuccess() {
        const success = document.createElement('div');
        success.className = 'fixed top-6 right-6 bg-green-500/90 backdrop-blur-md text-white px-6 py-4 rounded-xl shadow-xl border border-green-400/50 z-50 animate-slide-up';
        success.innerHTML = `
            <div class="flex items-center space-x-3">
                <i class="fas fa-check-circle text-green-300 text-xl"></i>
                <div>
                    <p class="font-bold">App Installed!</p>
                    <p class="text-sm text-green-200">Find it in your applications</p>
                </div>
            </div>
        `;
        
        document.body.appendChild(success);
        
        setTimeout(() => {
            success.style.opacity = '0';
            success.style.transform = 'translateY(-100%)';
            setTimeout(() => success.remove(), 300);
        }, 4000);
    }
    
    showUpdateNotification() {
        const update = document.createElement('div');
        update.className = 'fixed bottom-6 right-6 bg-purple-500/90 backdrop-blur-md text-white px-6 py-4 rounded-xl shadow-xl border border-purple-400/50 z-50 animate-slide-up';
        update.innerHTML = `
            <div class="flex items-center space-x-3">
                <i class="fas fa-sync-alt text-purple-300 text-xl animate-spin"></i>
                <div>
                    <p class="font-bold">Update Available</p>
                    <p class="text-sm text-purple-200">Restart to get the latest version</p>
                </div>
                <button onclick="window.location.reload()" class="ml-4 px-3 py-1 bg-white/20 rounded-lg hover:bg-white/30 transition-colors">
                    Reload
                </button>
            </div>
        `;
        
        document.body.appendChild(update);
    }
}

// Inicializálás modern DOM ready eseménykezelővel
document.addEventListener('DOMContentLoaded', function() {
    initializeApp();
});

/**
 * 🎯 App inicializálása fancy animációkkal
 */
async function initializeApp() {
    // Get DOM elements
    chatList = document.getElementById('chatList');
    
    // Initialize PWA
    new PWAInstaller();
    
    // Add entrance animations
    addEntranceAnimations();
    
    // Load chats with loading animation
    await loadChats();
    
    // Initialize theme system
    initializeTheme();
    
    // Add keyboard shortcuts
    addKeyboardShortcuts();
    
    // Initialize search functionality
    initializeSearch();
    
    console.log('🚀 ChatGPT Clone initialized successfully!');
}

/**
 * 🎨 Fancy entrance animations
 */
function addEntranceAnimations() {
    // Animate elements with stagger effect
    const animatedElements = document.querySelectorAll('.animate-fade-in');
    animatedElements.forEach((el, index) => {
        el.style.opacity = '0';
        el.style.transform = 'translateY(20px)';
        
        setTimeout(() => {
            el.style.transition = 'all 0.6s cubic-bezier(0.16, 1, 0.3, 1)';
            el.style.opacity = '1';
            el.style.transform = 'translateY(0)';
        }, index * 100);
    });
}

/**
 * 💾 Enhanced chat loading with smooth animations
 */
async function loadChats() {
    if (!chatList) return;
    
    // Show loading animation
    LoadingManager.show(chatList, 'Loading conversations...');
    
    try {
        const response = await fetch(API_BASE);
        if (response.ok) {
            chats = await response.json();
            await updateChatList();
            NotificationManager.show(`Loaded ${chats.length} conversations`, 'success', 2000);
        } else {
            throw new Error('Failed to load chats');
        }
    } catch (error) {
        console.error('Error loading chats:', error);
        NotificationManager.show('Failed to load conversations', 'error');
        showEmptyState();
    }
}

/**
 * 🎭 Enhanced chat list rendering with animations
 */
async function updateChatList() {
    if (!chatList) return;
    
    if (chats.length === 0) {
        showEmptyState();
        return;
    }
    
    // Create chat items with enhanced styling
    const chatItems = chats.map((chat, index) => createChatItem(chat, index)).join('');
    
    // Animate the content change
    chatList.style.opacity = '0.3';
    setTimeout(() => {
        chatList.innerHTML = chatItems;
        chatList.style.opacity = '1';
        
        // Add stagger animation to chat items
        const items = chatList.querySelectorAll('.chat-item-enhanced');
        items.forEach((item, index) => {
            item.style.opacity = '0';
            item.style.transform = 'translateX(-20px)';
            
            setTimeout(() => {
                item.style.transition = 'all 0.4s cubic-bezier(0.16, 1, 0.3, 1)';
                item.style.opacity = '1';
                item.style.transform = 'translateX(0)';
            }, index * 50);
        });
    }, 150);
}

/**
 * 🎨 Create enhanced chat item with modern styling
 */
function createChatItem(chat, index) {
    const messageCount = chat.messages ? chat.messages.length : 0;
    const lastActivity = formatRelativeTime(chat.updatedAt);
    const isActive = window.location.pathname === `/chat/${chat.id}`;
    
    return `
        <div class="chat-item-enhanced group relative p-4 rounded-2xl cursor-pointer transition-all duration-300 hover:bg-white/5 hover:scale-105 hover:shadow-xl ${isActive ? 'bg-blue-500/10 border border-blue-500/20' : 'hover:border-white/10 border border-transparent'}"
             onclick="openChatWithAnimation(${chat.id})"
             style="animation-delay: ${index * 0.05}s">
            
            <!-- Background gradient on hover -->
            <div class="absolute inset-0 bg-gradient-to-r from-blue-500/5 to-purple-500/5 rounded-2xl opacity-0 group-hover:opacity-100 transition-opacity duration-300"></div>
            
            <!-- Content -->
            <div class="relative z-10">
                <div class="flex items-start justify-between mb-2">
                    <h3 class="font-semibold text-white group-hover:text-blue-400 transition-colors duration-200 truncate flex-1 mr-2">
                        ${escapeHtml(chat.title)}
                    </h3>
                    <div class="flex items-center space-x-2 flex-shrink-0">
                        ${messageCount > 0 ? `
                            <span class="px-2 py-1 bg-blue-500/20 text-blue-400 rounded-full text-xs font-medium">
                                ${messageCount}
                            </span>
                        ` : ''}
                        <button onclick="event.stopPropagation(); deleteChatWithAnimation(${chat.id})"
                                class="opacity-0 group-hover:opacity-100 p-1 hover:bg-red-500/20 hover:text-red-400 rounded-lg transition-all duration-200"
                                title="Delete chat">
                            <i class="fas fa-trash text-xs"></i>
                        </button>
                    </div>
                </div>
                
                <div class="flex items-center justify-between text-sm">
                    <span class="text-gray-400">${lastActivity}</span>
                    <i class="fas fa-arrow-right text-gray-400 group-hover:text-blue-400 group-hover:translate-x-1 transition-all duration-200"></i>
                </div>
            </div>
        </div>
    `;
}

/**
 * 🚀 Enhanced chat opening with smooth transition
 */
function openChatWithAnimation(chatId) {
    // Add loading state to the clicked item
    const clickedItem = event.currentTarget;
    clickedItem.style.transform = 'scale(0.98)';
    clickedItem.style.opacity = '0.7';
    
    // Create loading overlay
    const loadingOverlay = document.createElement('div');
    loadingOverlay.className = 'fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center';
    loadingOverlay.innerHTML = `
        <div class="bg-gray-800/90 backdrop-blur-md rounded-2xl p-8 border border-gray-700/50 animate-fade-in">
            <div class="text-center">
                <div class="w-12 h-12 border-4 border-blue-200 rounded-full animate-spin border-t-blue-600 mx-auto mb-4"></div>
                <p class="text-white font-medium">Opening conversation...</p>
            </div>
        </div>
    `;
    
    document.body.appendChild(loadingOverlay);
    
    // Navigate with delay for smooth animation
    setTimeout(() => {
        window.location.href = `/chat/${chatId}`;
    }, 500);
}

/**
 * 🗑️ Enhanced chat deletion with confirmation modal
 */
async function deleteChatWithAnimation(chatId) {
    // Create custom confirmation modal
    const modal = document.createElement('div');
    modal.className = 'fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center animate-fade-in';
    modal.innerHTML = `
        <div class="bg-gray-800/95 backdrop-blur-md rounded-2xl p-8 border border-gray-700/50 max-w-md mx-4 animate-slide-up">
            <div class="text-center">
                <div class="w-16 h-16 bg-red-500/20 rounded-full flex items-center justify-center mx-auto mb-4">
                    <i class="fas fa-exclamation-triangle text-red-400 text-2xl"></i>
                </div>
                <h3 class="text-xl font-bold text-white mb-2">Delete Conversation</h3>
                <p class="text-gray-400 mb-6">Are you sure you want to delete this conversation? This action cannot be undone.</p>
                
                <div class="flex space-x-4">
                    <button onclick="this.closest('.fixed').remove()"
                            class="flex-1 px-6 py-3 bg-gray-700 hover:bg-gray-600 rounded-xl font-medium transition-colors duration-200">
                        Cancel
                    </button>
                    <button onclick="confirmDelete(${chatId})"
                            class="flex-1 px-6 py-3 bg-red-600 hover:bg-red-700 rounded-xl font-medium transition-colors duration-200">
                        Delete
                    </button>
                </div>
            </div>
        </div>
    `;
    
    document.body.appendChild(modal);
    
    // Add confirm delete function to global scope temporarily
    window.confirmDelete = async (id) => {
        modal.remove();
        await performDeleteChat(id);
        delete window.confirmDelete;
    };
}

/**
 * 💥 Perform chat deletion with animation
 */
async function performDeleteChat(chatId) {
    try {
        const response = await fetch(`${API_BASE}/${chatId}`, {
            method: 'DELETE'
        });
        
        if (response.ok) {
            // Find and animate out the deleted item
            const chatItem = document.querySelector(`[onclick*="${chatId}"]`);
            if (chatItem) {
                chatItem.style.transform = 'translateX(-100%) scale(0.8)';
                chatItem.style.opacity = '0';
                setTimeout(() => chatItem.remove(), 300);
            }
            
            // Update data
            chats = chats.filter(chat => chat.id !== chatId);
            
            // Show success notification
            NotificationManager.show('Conversation deleted successfully', 'success');
            
            // If we're viewing the deleted chat, redirect
            if (window.location.pathname === `/chat/${chatId}`) {
                setTimeout(() => window.location.href = '/', 500);
            }
            
            // Update list after animation
            setTimeout(() => updateChatList(), 400);
            
        } else {
            throw new Error('Failed to delete chat');
        }
    } catch (error) {
        console.error('Error deleting chat:', error);
        NotificationManager.show('Failed to delete conversation', 'error');
    }
}

/**
 * 🌟 Enhanced new chat creation
 */
async function createNewChat() {
    // Prevent multiple clicks
    if (isLoading) return;
    isLoading = true;
    
    // Show loading state
    const createButton = document.querySelector('[onclick="createNewChat()"]');
    if (createButton) {
        const originalText = createButton.innerHTML;
        createButton.innerHTML = '<i class="fas fa-spinner fa-spin mr-2"></i>Creating...';
        createButton.disabled = true;
    }
    
    try {
        const response = await fetch(API_BASE, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ title: 'New conversation' })
        });
        
        if (response.ok) {
            const newChat = await response.json();
            
            // Add to local array
            chats.unshift(newChat);
            
            // Show success notification
            NotificationManager.show('New conversation created!', 'success');
            
            // Navigate with animation
            setTimeout(() => {
                window.location.href = `/chat/${newChat.id}`;
            }, 500);
            
        } else {
            throw new Error('Failed to create chat');
        }
    } catch (error) {
        console.error('Error creating chat:', error);
        NotificationManager.show('Failed to create new conversation', 'error');
    } finally {
        isLoading = false;
        // Restore button
        if (createButton) {
            createButton.innerHTML = '<i class="fas fa-plus mr-3 group-hover:rotate-90 transition-transform duration-300"></i>Start New Conversation';
            createButton.disabled = false;
        }
    }
}

/**
 * 🔍 Initialize search functionality
 */
function initializeSearch() {
    // Add search functionality if search input exists
    const searchInput = document.getElementById('chatSearch');
    if (searchInput) {
        searchInput.addEventListener('input', debounce(handleSearch, 300));
    }
}

/**
 * 🔍 Handle chat search
 */
function handleSearch(event) {
    const query = event.target.value.toLowerCase().trim();
    
    if (!query) {
        updateChatList();
        return;
    }
    
    const filteredChats = chats.filter(chat => 
        chat.title.toLowerCase().includes(query) ||
        (chat.messages && chat.messages.some(msg => 
            msg.content.toLowerCase().includes(query)
        ))
    );
    
    // Update UI with filtered results
    if (filteredChats.length === 0) {
        chatList.innerHTML = `
            <div class="text-center py-8 animate-fade-in">
                <i class="fas fa-search text-4xl text-gray-400 mb-4"></i>
                <p class="text-gray-400">No conversations found for "${query}"</p>
            </div>
        `;
    } else {
        const filteredItems = filteredChats.map((chat, index) => createChatItem(chat, index)).join('');
        chatList.innerHTML = filteredItems;
    }
}

/**
 * 🎨 Show empty state with style
 */
function showEmptyState() {
    if (!chatList) return;
    
    chatList.innerHTML = `
        <div class="text-center py-12 animate-fade-in">
            <div class="w-20 h-20 bg-gradient-to-r from-blue-500/20 to-purple-500/20 rounded-full flex items-center justify-center mx-auto mb-6">
                <i class="fas fa-comments text-3xl text-blue-400"></i>
            </div>
            <h3 class="text-xl font-semibold text-white mb-2">No conversations yet</h3>
            <p class="text-gray-400 mb-6">Start your first conversation to see it here</p>
            <button onclick="createNewChat()" 
                    class="px-6 py-3 bg-gradient-to-r from-blue-600 to-purple-600 hover:from-blue-700 hover:to-purple-700 rounded-xl font-medium transition-all duration-300 transform hover:scale-105">
                <i class="fas fa-plus mr-2"></i>
                Start Chatting
            </button>
        </div>
    `;
}

/**
 * ⌨️ Add keyboard shortcuts
 */
function addKeyboardShortcuts() {
    document.addEventListener('keydown', (event) => {
        // Ctrl/Cmd + N: New chat
        if ((event.ctrlKey || event.metaKey) && event.key === 'n') {
            event.preventDefault();
            createNewChat();
        }
        
        // Escape: Close modals
        if (event.key === 'Escape') {
            const modals = document.querySelectorAll('.fixed.inset-0');
            modals.forEach(modal => modal.remove());
        }
    });
}

/**
 * 🎨 Theme system initialization
 */
function initializeTheme() {
    const themeToggle = document.getElementById('themeToggle');
    if (!themeToggle) return;
    
    // Load saved theme
    const savedTheme = localStorage.getItem('theme') || 'dark';
    document.documentElement.classList.toggle('dark', savedTheme === 'dark');
    updateThemeIcon(savedTheme === 'dark');
    
    // Theme toggle handler
    themeToggle.addEventListener('click', () => {
        const isDark = document.documentElement.classList.contains('dark');
        document.documentElement.classList.toggle('dark');
        localStorage.setItem('theme', isDark ? 'light' : 'dark');
        updateThemeIcon(!isDark);
        
        // Show theme change notification
        NotificationManager.show(`Switched to ${isDark ? 'light' : 'dark'} theme`, 'info', 2000);
    });
}

/**
 * 🎨 Update theme icon
 */
function updateThemeIcon(isDark) {
    const themeToggle = document.getElementById('themeToggle');
    if (!themeToggle) return;
    
    const icon = themeToggle.querySelector('i');
    if (icon) {
        icon.className = isDark ? 'fas fa-sun text-yellow-400 text-lg' : 'fas fa-moon text-slate-600 text-lg';
    }
}

/**
 * 🕒 Enhanced relative time formatting
 */
function formatRelativeTime(dateString) {
    const date = new Date(dateString);
    const now = new Date();
    const diff = now - date;
    
    const minute = 60 * 1000;
    const hour = minute * 60;
    const day = hour * 24;
    const week = day * 7;
    const month = day * 30;
    
    if (diff < minute) return 'just now';
    if (diff < hour) return `${Math.floor(diff / minute)}m ago`;
    if (diff < day) return `${Math.floor(diff / hour)}h ago`;
    if (diff < week) return `${Math.floor(diff / day)}d ago`;
    if (diff < month) return `${Math.floor(diff / week)}w ago`;
    
    return date.toLocaleDateString('en-US', { 
        month: 'short', 
        day: 'numeric',
        year: date.getFullYear() !== now.getFullYear() ? 'numeric' : undefined
    });
}

/**
 * 🛡️ Enhanced HTML escaping
 */
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * ⏱️ Debounce utility
 */
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

// 🎉 Export functions for global access
window.loadChats = loadChats;
window.createNewChat = createNewChat;
window.openChat = openChatWithAnimation;
window.deleteChat = deleteChatWithAnimation;

// 🚀 Ready message
console.log('🚀 Modern ChatGPT Clone JavaScript loaded successfully!');
