// 🚀 Modern ChatGPT Clone - Chat Interface JavaScript
// Advanced chat functionality with smooth animations and enhanced UX

// Chat specifikus változók
let currentChatId = null;
let messages = [];
let isLoading = false;
let isTyping = false;
let messageQueue = [];

// DOM elemek
let messagesContainer = null;
let messageInput = null;
let sendButton = null;
let chatTitleElement = null;

// API Base URL
const API_BASE = '/api/chats';

// WebSocket connection (for future real-time features)
let ws = null;

/**
 * 🎯 Chat oldal inicializálása
 */
document.addEventListener('DOMContentLoaded', function() {
    initializeChatInterface();
});

/**
 * 🚀 Chat interface inicializálása
 */
async function initializeChatInterface() {
    console.log('🚀 Initializing chat interface...');
    
    // Get chat ID from URL or hidden element
    currentChatId = getChatIdFromPage();
    
    if (!currentChatId) {
        showError('Chat ID not found');
        return;
    }
    
    // Initialize DOM elements
    setupDOMElements();
    
    // Setup event listeners
    setupEventListeners();
    
    // Load chat data
    await Promise.all([
        loadMessages(),
        loadChats() // Load sidebar chats
    ]);
    
    // Initialize advanced features
    initializeAdvancedFeatures();
    
    // Initialize search functionality
    initializeChatSearch();
    
    // Initialize sidebar events
    initializeSidebarEvents();
    
    // Check for URL prompt parameter
    handleURLPrompt();
    
    console.log('✅ Chat interface initialized successfully!');
}

/**
 * 🎯 Setup DOM elements
 */
function setupDOMElements() {
    messagesContainer = document.getElementById('messagesContainer');
    messageInput = document.getElementById('messageInput');
    sendButton = document.getElementById('sendButton');
    chatTitleElement = document.querySelector('h1, [th\\:text*="chat.title"]');
    
    if (!messagesContainer || !messageInput || !sendButton) {
        console.error('Required DOM elements not found');
        return;
    }
}

/**
 * 🎧 Setup event listeners
 */
function setupEventListeners() {
    // Message input events
    if (messageInput) {
        messageInput.addEventListener('input', handleInputChange);
        messageInput.addEventListener('keydown', handleKeyDown);
        messageInput.addEventListener('paste', handlePaste);
    }
    
    // Send button
    if (sendButton) {
        sendButton.addEventListener('click', sendMessage);
    }
    
    // Auto-scroll on window resize
    window.addEventListener('resize', debounce(scrollToBottom, 100));
    
    // Visibility change handling
    document.addEventListener('visibilitychange', handleVisibilityChange);
}

/**
 * 🔍 Get chat ID from page
 */
function getChatIdFromPage() {
    // Try to get from hidden element first
    const chatData = document.getElementById('chatData');
    if (chatData && chatData.dataset.chatId) {
        return parseInt(chatData.dataset.chatId);
    }
    
    // Fallback: get from URL
    const pathParts = window.location.pathname.split('/');
    const chatIndex = pathParts.indexOf('chat');
    if (chatIndex !== -1 && pathParts[chatIndex + 1]) {
        return parseInt(pathParts[chatIndex + 1]);
    }
    
    return null;
}

/**
 * 📋 Load chats for sidebar with enhanced error handling
 */
async function loadChats() {
    const chatListElement = document.getElementById('chatList');
    if (!chatListElement) {
        console.warn('Chat list element not found');
        return;
    }
    
    try {
        console.log('🔄 Loading chats...');
        
        // Show loading state
        chatListElement.innerHTML = `
            <div class="text-center text-gray-400 py-12 animate-pulse-gentle">
                <div class="relative inline-block mb-4">
                    <i class="fas fa-comments text-4xl animate-float"></i>
                    <div class="absolute -top-1 -right-1 w-3 h-3 bg-blue-400 rounded-full animate-ping"></div>
                </div>
                <p class="font-medium">Loading conversations...</p>
                <p class="text-sm text-gray-500 mt-1">Please wait</p>
            </div>
        `;
        
        const response = await fetch('/api/chats');
        console.log('📡 API Response status:', response.status);
        
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        }
        
        const chats = await response.json();
        console.log('📊 Loaded chats:', chats.length);
        
        // Store chats globally for search
        window.currentChats = chats;
        
        // Update chat list with animation
        try {
            await updateChatList(chats);
            console.log('✅ Chat list updated successfully');
        } catch (updateError) {
            console.error('❌ Error updating chat list:', updateError);
            // Fallback: simple list update without animation
            updateChatListSimple(chats);
        }
        
    } catch (error) {
        console.error('❌ Error loading chats:', error);
        showChatListError();
    }
}

/**
 * 🎨 Update chat list with smooth animations
 */
async function updateChatList(chats) {
    const chatListElement = document.getElementById('chatList');
    if (!chatListElement) {
        console.warn('Chat list element not found in updateChatList');
        return;
    }
    
    console.log('🎨 Updating chat list with', chats.length, 'chats');
    
    if (chats.length === 0) {
        showEmptyChatList();
        return;
    }
    
    try {
        // Create chat items with enhanced styling
        const chatItems = chats.map((chat, index) => {
            try {
                return createChatListItem(chat, index);
            } catch (itemError) {
                console.error('Error creating chat item:', itemError, chat);
                return ''; // Skip broken items
            }
        }).filter(item => item !== '').join('');
        
        console.log('📝 Generated', chatItems.length > 0 ? 'chat items' : 'no items');
        
        // Simple update without complex animation to avoid issues
        chatListElement.innerHTML = chatItems || '<div class="text-center py-8 text-gray-400">No conversations available</div>';
        
        // Add simple fade-in effect
        chatListElement.style.opacity = '0.3';
        setTimeout(() => {
            chatListElement.style.transition = 'opacity 0.3s ease';
            chatListElement.style.opacity = '1';
        }, 50);
        
    } catch (error) {
        console.error('❌ Error in updateChatList:', error);
        throw error; // Re-throw to trigger fallback
    }
}

/**
 * 🎨 Simple chat list update (fallback)
 */
function updateChatListSimple(chats) {
    const chatListElement = document.getElementById('chatList');
    if (!chatListElement) return;
    
    console.log('🔄 Using simple chat list update');
    
    if (chats.length === 0) {
        showEmptyChatList();
        return;
    }
    
    const chatItems = chats.map((chat, index) => {
        const messageCount = chat.messages ? chat.messages.length : 0;
        const isActive = currentChatId === chat.id;
        
        return `
            <div class="p-3 rounded-xl cursor-pointer transition-all duration-300 ${
                isActive ? 'bg-blue-500/20 border-blue-500/30' : 'hover:bg-white/5'
            } border border-transparent hover:border-white/10"
                 onclick="openChatFromSidebar(${chat.id})">
                <div class="flex items-start justify-between mb-2">
                    <h3 class="font-medium text-white truncate flex-1 mr-2 text-sm">
                        ${escapeHtml(chat.title || 'Untitled Chat')}
                    </h3>
                    ${messageCount > 0 ? `
                        <span class="px-2 py-1 bg-blue-500/20 text-blue-400 rounded-full text-xs">
                            ${messageCount}
                        </span>
                    ` : ''}
                </div>
                <div class="text-xs text-gray-400">
                    ${formatRelativeTime(chat.updatedAt || chat.createdAt)}
                </div>
            </div>
        `;
    }).join('');
    
    chatListElement.innerHTML = chatItems;
}

/**
 * 📱 Initialize sidebar events
 */
function initializeSidebarEvents() {
    const overlay = document.getElementById('sidebarOverlay');
    if (overlay) {
        overlay.addEventListener('click', () => {
            const sidebar = document.getElementById('sidebar');
            if (sidebar) {
                sidebar.classList.add('-translate-x-full');
                overlay.classList.add('opacity-0', 'invisible');
            }
        });
    }
    
    // Handle escape key
    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            const sidebar = document.getElementById('sidebar');
            const overlay = document.getElementById('sidebarOverlay');
            if (sidebar && overlay && !sidebar.classList.contains('-translate-x-full')) {
                sidebar.classList.add('-translate-x-full');
                overlay.classList.add('opacity-0', 'invisible');
            }
        }
    });
}

function initializeChatSearch() {
    const searchInput = document.getElementById('chatSearch');
    if (searchInput) {
        searchInput.addEventListener('input', debounce(handleChatSearch, 300));
    }
}

/**
 * 🔍 Handle chat search
 */
function handleChatSearch(event) {
    const query = event.target.value.toLowerCase().trim();
    const chatListElement = document.getElementById('chatList');
    
    if (!query) {
        loadChats(); // Reload all chats
        return;
    }
    
    // Filter current chats (stored globally after load)
    if (window.currentChats) {
        const filteredChats = window.currentChats.filter(chat => 
            chat.title.toLowerCase().includes(query) ||
            (chat.messages && chat.messages.some(msg => 
                msg.content.toLowerCase().includes(query)
            ))
        );
        
        if (filteredChats.length === 0) {
            chatListElement.innerHTML = `
                <div class="text-center py-8 animate-fade-in">
                    <i class="fas fa-search text-4xl text-gray-400 mb-4"></i>
                    <p class="text-gray-400">No conversations found for "${escapeHtml(query)}"</p>
                    <button onclick="document.getElementById('chatSearch').value=''; loadChats();" 
                            class="mt-4 px-4 py-2 bg-gray-700 hover:bg-gray-600 rounded-xl font-medium transition-colors duration-200 text-sm">
                        <i class="fas fa-times mr-2"></i>
                        Clear Search
                    </button>
                </div>
            `;
        } else {
            updateChatList(filteredChats);
        }
    }
}

function createChatListItem(chat, index) {
    if (!chat) {
        console.warn('Chat object is null/undefined');
        return '';
    }
    
    try {
        const messageCount = chat.messages ? chat.messages.length : 0;
        const lastActivity = formatRelativeTime(chat.updatedAt || chat.createdAt || new Date().toISOString());
        const isActive = currentChatId === chat.id;
        const chatTitle = escapeHtml(chat.title || 'Untitled Chat');
        
        return `
            <div class="sidebar-chat-item sidebar-item group p-3 rounded-xl cursor-pointer transition-all duration-300 ${
                isActive ? 'bg-blue-500/20 border-blue-500/30' : 'hover:bg-white/5'
            } border border-transparent hover:border-white/10"
                 onclick="openChatFromSidebar(${chat.id || 0})"
                 style="animation-delay: ${index * 0.05}s">
                
                <div class="flex items-start justify-between mb-2">
                    <h3 class="font-medium text-white group-hover:text-blue-400 transition-colors duration-200 truncate flex-1 mr-2 text-sm">
                        ${chatTitle}
                    </h3>
                    <div class="flex items-center space-x-1 flex-shrink-0">
                        ${messageCount > 0 ? `
                            <span class="px-2 py-1 bg-blue-500/20 text-blue-400 rounded-full text-xs">
                                ${messageCount}
                            </span>
                        ` : ''}
                        <button onclick="event.stopPropagation(); deleteChatFromSidebar(${chat.id || 0})"
                                class="opacity-0 group-hover:opacity-100 p-1 hover:bg-red-500/20 hover:text-red-400 rounded transition-all duration-200"
                                title="Delete chat">
                            <i class="fas fa-trash text-xs"></i>
                        </button>
                    </div>
                </div>
                
                <div class="flex items-center justify-between text-xs">
                    <span class="text-gray-400">${lastActivity}</span>
                    <i class="fas fa-arrow-right text-gray-400 group-hover:text-blue-400 group-hover:translate-x-1 transition-all duration-200"></i>
                </div>
            </div>
        `;
    } catch (error) {
        console.error('Error creating chat list item:', error, chat);
        return ''; // Return empty string for broken items
    }
}

/**
 * 💬 Load messages with enhanced error handling and debug
 */
async function loadMessages() {
    if (!currentChatId || !messagesContainer) {
        console.warn('Cannot load messages - missing chatId or container:', {currentChatId, messagesContainer});
        return;
    }
    
    try {
        console.log('📬 Loading messages for chat ID:', currentChatId);
        showLoadingState();
        
        const response = await fetch(`${API_BASE}/${currentChatId}/messages`);
        console.log('📡 Messages API Response status:', response.status);
        
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        }
        
        messages = await response.json();
        console.log('📨 Loaded messages:', messages.length);
        
        // Display messages with animation
        try {
            await displayMessages();
            console.log('✅ Messages displayed successfully');
        } catch (displayError) {
            console.error('❌ Error displaying messages:', displayError);
            // Fallback: simple message display
            displayMessagesSimple();
        }
        
        // Update page title if we have messages
        if (messages.length > 0) {
            updatePageTitle();
        }
        
    } catch (error) {
        console.error('❌ Error loading messages:', error);
        showErrorState('Failed to load messages. Please refresh the page.');
    }
}

/**
 * 🎨 Display messages with smooth animations and debug
 */
async function displayMessages() {
    if (!messagesContainer) {
        console.warn('Messages container not found');
        return;
    }
    
    console.log('🎨 Displaying', messages.length, 'messages');
    
    // Hide sample prompts if messages exist
    const samplePrompts = document.getElementById('samplePrompts');
    if (samplePrompts) {
        samplePrompts.style.display = messages.length > 0 ? 'none' : 'grid';
    }
    
    if (messages.length === 0) {
        console.log('📭 No messages, showing welcome state');
        showWelcomeState();
        return;
    }
    
    // Clear container
    messagesContainer.innerHTML = '';
    
    try {
        // Add messages with stagger animation
        for (let i = 0; i < messages.length; i++) {
            try {
                const messageElement = createMessageElement(messages[i]);
                messagesContainer.appendChild(messageElement);
                
                // Animate message appearance
                setTimeout(() => {
                    messageElement.classList.add('animate-message-appear');
                }, i * 50);
            } catch (messageError) {
                console.error('Error creating message element:', messageError, messages[i]);
                // Skip broken messages
            }
        }
        
        // Scroll to bottom after all messages are added
        setTimeout(scrollToBottom, messages.length * 50 + 100);
        console.log('✅ Messages animation completed');
        
    } catch (error) {
        console.error('❌ Error in displayMessages animation:', error);
        throw error; // Re-throw for fallback
    }
}

/**
 * 🎨 Simple message display (fallback)
 */
function displayMessagesSimple() {
    if (!messagesContainer) return;
    
    console.log('🔄 Using simple message display');
    
    // Hide sample prompts if messages exist
    const samplePrompts = document.getElementById('samplePrompts');
    if (samplePrompts) {
        samplePrompts.style.display = messages.length > 0 ? 'none' : 'grid';
    }
    
    if (messages.length === 0) {
        showWelcomeState();
        return;
    }
    
    // Clear container and add messages simply
    messagesContainer.innerHTML = '';
    
    messages.forEach((message, index) => {
        try {
            const messageElement = createSimpleMessageElement(message);
            messagesContainer.appendChild(messageElement);
        } catch (error) {
            console.error('Error creating simple message:', error, message);
        }
    });
    
    scrollToBottom();
}

/**
 * 🎨 Create simple message element (fallback)
 */
function createSimpleMessageElement(message) {
    const isUser = message.type === 'USER';
    const time = formatMessageTime(message.createdAt);
    
    const messageDiv = document.createElement('div');
    messageDiv.className = `flex ${isUser ? 'justify-end' : 'justify-start'} mb-4`;
    
    const bubbleClass = isUser ? 'bg-blue-600 text-white' : 'bg-gray-700 text-white';
    const alignmentClass = isUser ? 'ml-12' : 'mr-12';
    
    messageDiv.innerHTML = `
        <div class="${alignmentClass} max-w-3xl">
            <div class="${bubbleClass} rounded-2xl px-4 py-3">
                <div class="whitespace-pre-wrap break-words">${escapeHtml(message.content)}</div>
                <div class="text-xs opacity-70 mt-2">${time}</div>
            </div>
        </div>
    `;
    
    return messageDiv;
}

/**
 * 🎨 Create enhanced message element
 */
function createMessageElement(message) {
    const isUser = message.type === 'USER';
    const time = formatMessageTime(message.createdAt);
    
    const messageDiv = document.createElement('div');
    messageDiv.className = `message-wrapper opacity-0 transform translate-y-4 transition-all duration-400 ease-out flex ${isUser ? 'justify-end' : 'justify-start'} mb-6`;
    
    messageDiv.innerHTML = `
        <div class="flex ${isUser ? 'flex-row-reverse' : 'flex-row'} items-start space-x-3 max-w-4xl w-full">
            <!-- Avatar -->
            <div class="flex-shrink-0 w-10 h-10 rounded-full flex items-center justify-center ${isUser ? 'bg-blue-600 ml-3' : 'bg-gray-600 mr-3'} shadow-lg">
                <i class="fas ${isUser ? 'fa-user' : 'fa-robot'} text-white"></i>
            </div>
            
            <!-- Message Content -->
            <div class="message-content-wrapper flex-1 ${isUser ? 'mr-3' : 'ml-3'}">
                <div class="message-bubble ${isUser ? 'message-user' : 'message-assistant'} px-6 py-4 relative group">
                    <!-- Message Text -->
                    <div class="message-text text-white/95 leading-relaxed whitespace-pre-wrap break-words">
                        ${formatMessageContent(message.content)}
                    </div>
                    
                    <!-- Message Actions -->
                    <div class="message-actions opacity-0 group-hover:opacity-100 absolute -top-3 ${isUser ? 'left-4' : 'right-4'} transition-opacity duration-200">
                        <div class="flex space-x-1">
                            ${!isUser ? `
                                <button onclick="copyMessage(this)" 
                                        class="p-2 bg-gray-700/80 backdrop-blur-sm hover:bg-gray-600/80 rounded-lg transition-colors duration-200" 
                                        title="Copy message">
                                    <i class="fas fa-copy text-xs text-gray-300"></i>
                                </button>
                            ` : ''}
                            <button onclick="showMessageInfo(this, '${time}')" 
                                    class="p-2 bg-gray-700/80 backdrop-blur-sm hover:bg-gray-600/80 rounded-lg transition-colors duration-200" 
                                    title="Message info">
                                <i class="fas fa-info text-xs text-gray-300"></i>
                            </button>
                        </div>
                    </div>
                    
                    <!-- Message Time -->
                    <div class="message-time text-xs ${isUser ? 'text-blue-200' : 'text-gray-400'} mt-3 opacity-70">
                        ${time}
                    </div>
                </div>
            </div>
        </div>
    `;
    
    // Add appear animation after a brief delay
    setTimeout(() => {
        messageDiv.classList.remove('opacity-0', 'translate-y-4');
    }, 50);
    
    return messageDiv;
}

/**
 * 📝 Format message content with enhanced rendering
 */
function formatMessageContent(content) {
    // Basic HTML escaping
    let formatted = escapeHtml(content);
    
    // Format code blocks
    formatted = formatted.replace(/```([^`]+)```/g, '<pre class="bg-gray-800/50 rounded-lg p-4 mt-2 mb-2 overflow-x-auto border border-gray-700/50"><code>$1</code></pre>');
    
    // Format inline code
    formatted = formatted.replace(/`([^`]+)`/g, '<code class="bg-gray-800/50 px-2 py-1 rounded text-blue-400 font-mono text-sm">$1</code>');
    
    // Format bold text
    formatted = formatted.replace(/\*\*([^*]+)\*\*/g, '<strong class="font-semibold text-white">$1</strong>');
    
    // Format italic text
    formatted = formatted.replace(/\*([^*]+)\*/g, '<em class="italic">$1</em>');
    
    // Format links (basic URL detection)
    formatted = formatted.replace(/(https?:\/\/[^\s]+)/g, '<a href="$1" target="_blank" class="text-blue-400 hover:text-blue-300 underline transition-colors">$1</a>');
    
    return formatted;
}

/**
 * 🚀 Enhanced new chat creation
 */
async function createNewChat() {
    // Prevent multiple clicks
    if (isLoading) return;
    isLoading = true;
    
    try {
        // Show loading notification
        showLoadingNotification('Creating new conversation...');
        
        const response = await fetch('/api/chats', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ title: 'New conversation' })
        });
        
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        }
        
        const newChat = await response.json();
        
        // Show success notification
        showSuccessNotification('New conversation created!');
        
        // Navigate with animation delay
        setTimeout(() => {
            window.location.href = `/chat/${newChat.id}`;
        }, 500);
        
    } catch (error) {
        console.error('Error creating chat:', error);
        showErrorMessage('Failed to create new conversation');
    } finally {
        isLoading = false;
    }
}

/**
 * 🔄 Open chat from sidebar
 */
function openChatFromSidebar(chatId) {
    if (chatId === currentChatId) return; // Already on this chat
    
    // Add loading animation to clicked item
    const clickedItem = event.currentTarget;
    clickedItem.style.transform = 'scale(0.98)';
    clickedItem.style.opacity = '0.7';
    
    // Show loading overlay
    showLoadingNotification('Opening conversation...');
    
    // Navigate with delay for smooth animation
    setTimeout(() => {
        window.location.href = `/chat/${chatId}`;
    }, 300);
}

/**
 * 🗑️ Delete chat from sidebar
 */
async function deleteChatFromSidebar(chatId) {
    if (!confirm('Are you sure you want to delete this conversation? This action cannot be undone.')) {
        return;
    }
    
    try {
        const response = await fetch(`/api/chats/${chatId}`, {
            method: 'DELETE'
        });
        
        if (!response.ok) {
            throw new Error('Failed to delete chat');
        }
        
        // If we're viewing the deleted chat, redirect
        if (currentChatId === chatId) {
            showSuccessNotification('Conversation deleted. Redirecting...');
            setTimeout(() => window.location.href = '/', 1000);
            return;
        }
        
        // Otherwise, just refresh the sidebar
        showSuccessNotification('Conversation deleted successfully');
        loadChats();
        
    } catch (error) {
        console.error('Error deleting chat:', error);
        showErrorMessage('Failed to delete conversation');
    }
}

/**
 * 🎨 Show empty chat list
 */
function showEmptyChatList() {
    const chatListElement = document.getElementById('chatList');
    if (!chatListElement) return;
    
    chatListElement.innerHTML = `
        <div class="text-center py-8 animate-fade-in">
            <div class="w-16 h-16 bg-gradient-to-r from-blue-500/20 to-purple-500/20 rounded-full flex items-center justify-center mx-auto mb-4">
                <i class="fas fa-comments text-2xl text-blue-400"></i>
            </div>
            <h3 class="text-lg font-semibold text-white mb-2">No conversations yet</h3>
            <p class="text-gray-400 mb-4 text-sm">Start your first conversation</p>
            <button onclick="createNewChat()" 
                    class="px-4 py-2 bg-gradient-to-r from-blue-600 to-purple-600 hover:from-blue-700 hover:to-purple-700 rounded-xl font-medium transition-all duration-300 transform hover:scale-105 text-sm">
                <i class="fas fa-plus mr-2"></i>
                Start Chatting
            </button>
        </div>
    `;
}

/**
 * ❌ Show chat list error
 */
function showChatListError() {
    const chatListElement = document.getElementById('chatList');
    if (!chatListElement) return;
    
    console.log('🚫 Showing chat list error state');
    
    chatListElement.innerHTML = `
        <div class="text-center py-8 animate-fade-in">
            <div class="w-16 h-16 bg-red-500/20 rounded-full flex items-center justify-center mx-auto mb-4">
                <i class="fas fa-exclamation-triangle text-2xl text-red-400"></i>
            </div>
            <h3 class="text-lg font-semibold text-white mb-2">Error Loading</h3>
            <p class="text-gray-400 mb-4 text-sm">Failed to load conversations</p>
            <div class="space-y-2">
                <button onclick="loadChats()" 
                        class="px-4 py-2 bg-gray-700 hover:bg-gray-600 rounded-xl font-medium transition-colors duration-200 text-sm">
                    <i class="fas fa-refresh mr-2"></i>
                    Try Again
                </button>
                <br>
                <button onclick="showEmptyChatList()" 
                        class="px-4 py-2 bg-blue-600 hover:bg-blue-700 rounded-xl font-medium transition-colors duration-200 text-sm">
                    <i class="fas fa-plus mr-2"></i>
                    Create New Chat
                </button>
            </div>
        </div>
    `;
}

/**
 * 📢 Notification helpers
 */
function showLoadingNotification(message) {
    // Remove existing notifications
    const existing = document.querySelector('.notification-overlay');
    if (existing) existing.remove();
    
    const notification = document.createElement('div');
    notification.className = 'notification-overlay fixed top-6 right-6 z-50 bg-blue-500/90 backdrop-blur-md text-white px-4 py-3 rounded-xl shadow-xl border border-blue-400/50 animate-slide-up';
    notification.innerHTML = `
        <div class="flex items-center space-x-3">
            <i class="fas fa-spinner fa-spin"></i>
            <span class="font-medium">${message}</span>
        </div>
    `;
    
    document.body.appendChild(notification);
}

function showSuccessNotification(message) {
    // Remove existing notifications
    const existing = document.querySelector('.notification-overlay');
    if (existing) existing.remove();
    
    const notification = document.createElement('div');
    notification.className = 'notification-overlay fixed top-6 right-6 z-50 bg-green-500/90 backdrop-blur-md text-white px-4 py-3 rounded-xl shadow-xl border border-green-400/50 animate-slide-up';
    notification.innerHTML = `
        <div class="flex items-center space-x-3">
            <i class="fas fa-check-circle"></i>
            <span class="font-medium">${message}</span>
        </div>
    `;
    
    document.body.appendChild(notification);
    
    // Auto-remove after 3 seconds
    setTimeout(() => {
        if (notification.parentElement) {
            notification.style.opacity = '0';
            notification.style.transform = 'translateX(100%)';
            setTimeout(() => notification.remove(), 300);
        }
    }, 3000);
}

/**
 * 🕒 Format relative time with safe fallbacks
 */
function formatRelativeTime(dateString) {
    if (!dateString) {
        return 'unknown';
    }
    
    try {
        const date = new Date(dateString);
        if (isNaN(date.getTime())) {
            return 'invalid date';
        }
        
        const now = new Date();
        const diff = now - date;
        
        const minute = 60 * 1000;
        const hour = minute * 60;
        const day = hour * 24;
        const week = day * 7;
        
        if (diff < minute) return 'now';
        if (diff < hour) return `${Math.floor(diff / minute)}m`;
        if (diff < day) return `${Math.floor(diff / hour)}h`;
        if (diff < week) return `${Math.floor(diff / day)}d`;
        
        return date.toLocaleDateString('en-US', { 
            month: 'short', 
            day: 'numeric'
        });
    } catch (error) {
        console.warn('Error formatting date:', dateString, error);
        return 'unknown';
    }
}

/**
 * 💬 Load messages with enhanced error handling
 */
async function sendMessage() {
    const content = messageInput.value.trim();
    if (!content || isLoading || !currentChatId) {
        return;
    }
    
    // Disable input and show loading state
    setLoadingState(true);
    
    // Clear input immediately for better UX
    const originalContent = content;
    messageInput.value = '';
    adjustTextareaHeight();
    
    // Create and add user message immediately
    const userMessage = {
        type: 'USER',
        content: originalContent,
        createdAt: new Date().toISOString()
    };
    
    // Add to messages array and display
    messages.push(userMessage);
    addMessageToUI(userMessage);
    
    // Show typing indicator
    showTypingIndicator();
    
    try {
        const response = await fetch(`${API_BASE}/${currentChatId}/messages`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ 
                content: originalContent,
                chatId: currentChatId,
                type: 'USER'
            })
        });
        
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        }
        
        const assistantMessage = await response.json();
        
        // Remove typing indicator
        hideTypingIndicator();
        
        // Add AI response with animation
        messages.push(assistantMessage);
        addMessageToUI(assistantMessage);
        
        // Update chat title if this is the first message
        if (messages.filter(m => m.type === 'USER').length === 1) {
            updateChatTitle(originalContent);
        }
        
        // Refresh sidebar after successful message
        if (window.loadChats) {
            window.loadChats();
        } else {
            loadChats(); // Use local function
        }
        
    } catch (error) {
        console.error('Error sending message:', error);
        hideTypingIndicator();
        
        // Show error message
        showErrorMessage('Failed to send message. Please try again.');
        
        // Restore message input
        messageInput.value = originalContent;
        adjustTextareaHeight();
        
    } finally {
        setLoadingState(false);
        messageInput.focus();
    }
}

/**
 * 🎨 Add message to UI with animation
 */
function addMessageToUI(message) {
    if (!messagesContainer) return;
    
    // Hide welcome state elements
    const welcomeElements = messagesContainer.querySelectorAll('.text-center');
    welcomeElements.forEach(el => {
        if (el.textContent.includes('How can I help')) {
            el.style.display = 'none';
        }
    });
    
    // Hide sample prompts
    const samplePrompts = document.getElementById('samplePrompts');
    if (samplePrompts) {
        samplePrompts.style.display = 'none';
    }
    
    const messageElement = createMessageElement(message);
    messagesContainer.appendChild(messageElement);
    
    // Scroll to bottom with smooth animation
    setTimeout(scrollToBottom, 100);
}

/**
 * ⌨️ Show typing indicator
 */
function showTypingIndicator() {
    if (!messagesContainer) return;
    
    const typingDiv = document.createElement('div');
    typingDiv.id = 'typingIndicator';
    typingDiv.className = 'flex justify-start mb-4 animate-fade-in';
    
    typingDiv.innerHTML = `
        <div class="flex items-start space-x-3 max-w-4xl">
            <div class="flex-shrink-0 w-10 h-10 rounded-full bg-gray-600 flex items-center justify-center mr-3 shadow-lg">
                <i class="fas fa-robot text-white"></i>
            </div>
            <div class="message-assistant px-6 py-4">
                <div class="flex items-center space-x-2">
                    <div class="typing-dots flex space-x-1">
                        <div class="typing-dot"></div>
                        <div class="typing-dot"></div>
                        <div class="typing-dot"></div>
                    </div>
                    <span class="text-sm text-gray-400 ml-3">AI is thinking...</span>
                </div>
            </div>
        </div>
    `;
    
    messagesContainer.appendChild(typingDiv);
    scrollToBottom();
}

/**
 * ⌨️ Hide typing indicator
 */
function hideTypingIndicator() {
    const typingIndicator = document.getElementById('typingIndicator');
    if (typingIndicator) {
        typingIndicator.style.opacity = '0';
        typingIndicator.style.transform = 'translateY(-10px)';
        setTimeout(() => typingIndicator.remove(), 200);
    }
}

/**
 * 🎯 Set loading state
 */
function setLoadingState(loading) {
    isLoading = loading;
    
    if (sendButton) {
        sendButton.disabled = loading;
        const icon = sendButton.querySelector('i');
        if (icon) {
            icon.className = loading ? 'fas fa-spinner fa-spin text-white' : 'fas fa-paper-plane text-white';
        }
    }
    
    if (messageInput) {
        messageInput.disabled = loading;
        messageInput.placeholder = loading ? 'Sending message...' : 'Message ChatGPT Clone...';
    }
}

/**
 * 📏 Auto-adjust textarea height
 */
function adjustTextareaHeight() {
    if (!messageInput) return;
    
    messageInput.style.height = 'auto';
    const newHeight = Math.min(messageInput.scrollHeight, 120);
    messageInput.style.height = newHeight + 'px';
    
    // Update send button position if needed
    if (sendButton) {
        sendButton.style.bottom = newHeight > 50 ? '8px' : '8px';
    }
}

/**
 * ⌨️ Handle input changes
 */
function handleInputChange() {
    adjustTextareaHeight();
    
    // Show/hide send button based on content
    const hasContent = messageInput.value.trim().length > 0;
    if (sendButton) {
        sendButton.style.opacity = hasContent ? '1' : '0.5';
        sendButton.style.transform = hasContent ? 'scale(1.05)' : 'scale(1)';
    }
}

/**
 * ⌨️ Handle keyboard shortcuts
 */
function handleKeyDown(event) {
    if (event.key === 'Enter') {
        if (event.shiftKey) {
            // Shift+Enter: new line (default behavior)
            return;
        } else {
            // Enter: send message
            event.preventDefault();
            sendMessage();
        }
    }
    
    // Escape: clear input
    if (event.key === 'Escape') {
        messageInput.value = '';
        adjustTextareaHeight();
        messageInput.blur();
    }
}

/**
 * 📋 Handle paste events
 */
function handlePaste(event) {
    // Allow default paste behavior
    setTimeout(adjustTextareaHeight, 10);
}

/**
 * 👁️ Handle visibility change
 */
function handleVisibilityChange() {
    if (!document.hidden && messageInput) {
        messageInput.focus();
    }
}

/**
 * 🔗 Handle URL prompt parameter
 */
function handleURLPrompt() {
    const urlParams = new URLSearchParams(window.location.search);
    const prompt = urlParams.get('prompt');
    
    if (prompt && messageInput) {
        messageInput.value = prompt;
        adjustTextareaHeight();
        
        // Auto-send after a short delay for better UX
        setTimeout(() => {
            if (messageInput.value === prompt) {
                sendMessage();
            }
        }, 1000);
        
        // Clean URL
        window.history.replaceState({}, document.title, window.location.pathname);
    }
}

/**
 * 🎨 Show loading state with timeout
 */
function showLoadingState() {
    if (!messagesContainer) return;
    
    console.log('⏳ Showing loading state');
    
    messagesContainer.innerHTML = `
        <div class="flex items-center justify-center py-20 animate-fade-in">
            <div class="text-center">
                <div class="relative mb-6">
                    <div class="w-16 h-16 border-4 border-blue-200 rounded-full animate-spin border-t-blue-600 mx-auto"></div>
                    <div class="absolute inset-0 w-16 h-16 border-2 border-purple-200 rounded-full animate-ping mx-auto opacity-20"></div>
                </div>
                <h3 class="text-xl font-semibold text-white mb-2">Loading conversation...</h3>
                <p class="text-gray-400">Please wait while we fetch your messages</p>
                <div class="mt-4">
                    <button onclick="location.reload()" 
                            class="px-4 py-2 bg-gray-700 hover:bg-gray-600 rounded-xl font-medium transition-colors duration-200 text-sm">
                        <i class="fas fa-refresh mr-2"></i>
                        Refresh Page
                    </button>
                </div>
            </div>
        </div>
    `;
    
    // Add timeout to prevent infinite loading
    setTimeout(() => {
        if (messagesContainer && messagesContainer.innerHTML.includes('Loading conversation')) {
            console.warn('⚠️ Loading timeout reached');
            showErrorState('Loading took too long. Please try refreshing the page.');
        }
    }, 10000); // 10 second timeout
}

/**
 * 🎨 Show welcome state
 */
function showWelcomeState() {
    // Welcome state is already in the HTML, just ensure it's visible
    const welcomeElements = messagesContainer.querySelectorAll('.text-center');
    welcomeElements.forEach(el => {
        if (el.textContent.includes('How can I help')) {
            el.style.display = 'block';
        }
    });
    
    const samplePrompts = document.getElementById('samplePrompts');
    if (samplePrompts) {
        samplePrompts.style.display = 'grid';
    }
}

/**
 * ❌ Show error state
 */
function showErrorState(message) {
    if (!messagesContainer) return;
    
    messagesContainer.innerHTML = `
        <div class="flex items-center justify-center py-20 animate-fade-in">
            <div class="text-center">
                <div class="w-16 h-16 bg-red-500/20 rounded-full flex items-center justify-center mx-auto mb-6">
                    <i class="fas fa-exclamation-triangle text-red-400 text-2xl"></i>
                </div>
                <h3 class="text-xl font-semibold text-white mb-2">Something went wrong</h3>
                <p class="text-gray-400 mb-6">${message}</p>
                <button onclick="location.reload()" 
                        class="px-6 py-3 bg-blue-600 hover:bg-blue-700 rounded-xl font-medium transition-colors duration-200">
                    <i class="fas fa-refresh mr-2"></i>
                    Retry
                </button>
            </div>
        </div>
    `;
}

/**
 * ⚠️ Show error message as temporary notification
 */
function showErrorMessage(message) {
    // Create error notification
    const errorDiv = document.createElement('div');
    errorDiv.className = 'fixed bottom-24 right-6 bg-red-500/90 backdrop-blur-md text-white px-6 py-3 rounded-xl shadow-xl border border-red-400/50 animate-slide-up z-50';
    errorDiv.innerHTML = `
        <div class="flex items-center space-x-3">
            <i class="fas fa-exclamation-circle"></i>
            <span>${message}</span>
            <button onclick="this.parentElement.parentElement.remove()" class="ml-2 hover:opacity-70">
                <i class="fas fa-times"></i>
            </button>
        </div>
    `;
    
    document.body.appendChild(errorDiv);
    
    // Auto-remove after 5 seconds
    setTimeout(() => {
        if (errorDiv.parentElement) {
            errorDiv.style.opacity = '0';
            errorDiv.style.transform = 'translateY(100%)';
            setTimeout(() => errorDiv.remove(), 300);
        }
    }, 5000);
}

/**
 * 📜 Smooth scroll to bottom
 */
function scrollToBottom() {
    if (!messagesContainer) return;
    
    const scrollOptions = {
        top: messagesContainer.scrollHeight,
        behavior: 'smooth'
    };
    
    messagesContainer.scrollTo(scrollOptions);
}

/**
 * 🏷️ Update chat title automatically
 */
async function updateChatTitle(firstMessage) {
    if (!currentChatId) return;
    
    // Generate a title from the first message (first 50 characters)
    const title = firstMessage.length > 50 
        ? firstMessage.substring(0, 47) + '...' 
        : firstMessage;
    
    try {
        const response = await fetch(`${API_BASE}/${currentChatId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ title })
        });
        
        if (response.ok) {
            // Update page title
            document.title = `${title} - ChatGPT Clone`;
            
            // Update header title if exists
            if (chatTitleElement) {
                chatTitleElement.textContent = title;
            }
            
            // Refresh sidebar
            if (window.loadChats) {
                window.loadChats();
            }
        }
    } catch (error) {
        console.error('Error updating chat title:', error);
    }
}

/**
 * 📄 Update page title
 */
function updatePageTitle() {
    if (messages.length > 0) {
        const firstUserMessage = messages.find(m => m.type === 'USER');
        if (firstUserMessage) {
            const title = firstUserMessage.content.length > 50 
                ? firstUserMessage.content.substring(0, 47) + '...' 
                : firstUserMessage.content;
            document.title = `${title} - ChatGPT Clone`;
        }
    }
}

/**
 * 📋 Copy message content
 */
function copyMessage(button) {
    const messageText = button.closest('.message-bubble').querySelector('.message-text').textContent;
    
    navigator.clipboard.writeText(messageText).then(() => {
        // Show success feedback
        const icon = button.querySelector('i');
        const originalClass = icon.className;
        icon.className = 'fas fa-check text-xs text-green-400';
        
        setTimeout(() => {
            icon.className = originalClass;
        }, 2000);
    }).catch(err => {
        console.error('Failed to copy message:', err);
    });
}

/**
 * ℹ️ Show message info
 */
function showMessageInfo(button, time) {
    // Create info tooltip
    const tooltip = document.createElement('div');
    tooltip.className = 'absolute bg-gray-800/95 backdrop-blur-sm text-white px-3 py-2 rounded-lg text-sm z-50 border border-gray-700/50';
    tooltip.textContent = `Sent at ${time}`;
    
    // Position tooltip
    const rect = button.getBoundingClientRect();
    tooltip.style.top = (rect.top - 40) + 'px';
    tooltip.style.left = rect.left + 'px';
    
    document.body.appendChild(tooltip);
    
    // Remove after delay
    setTimeout(() => tooltip.remove(), 3000);
}

/**
 * 📱 Toggle sidebar for mobile
 */
function toggleSidebar() {
    const sidebar = document.getElementById('sidebar');
    const overlay = document.getElementById('sidebarOverlay');
    
    if (!sidebar || !overlay) return;
    
    const isOpen = !sidebar.classList.contains('-translate-x-full');
    
    if (isOpen) {
        // Close sidebar
        sidebar.classList.add('-translate-x-full');
        overlay.classList.add('opacity-0', 'invisible');
    } else {
        // Open sidebar
        sidebar.classList.remove('-translate-x-full');
        overlay.classList.remove('opacity-0', 'invisible');
    }
}

/**
 * 🎨 Initialize advanced features
 */
function initializeAdvancedFeatures() {
    // Add custom CSS for typing animation
    const style = document.createElement('style');
    style.textContent = `
        .typing-dot {
            width: 8px;
            height: 8px;
            border-radius: 50%;
            background-color: #6b7280;
            animation: typing 1.4s infinite ease-in-out;
        }
        
        .typing-dot:nth-child(1) { animation-delay: -0.32s; }
        .typing-dot:nth-child(2) { animation-delay: -0.16s; }
        .typing-dot:nth-child(3) { animation-delay: 0s; }
        
        @keyframes typing {
            0%, 80%, 100% { transform: scale(0.8); opacity: 0.5; }
            40% { transform: scale(1.2); opacity: 1; }
        }
        
        .animate-slide-up {
            animation: slideUp 0.3s ease-out;
        }
        
        @keyframes slideUp {
            from { transform: translateY(100%); opacity: 0; }
            to { transform: translateY(0); opacity: 1; }
        }
    `;
    document.head.appendChild(style);
    
    // Focus on message input
    if (messageInput) {
        messageInput.focus();
    }
}

/**
 * 🚀 Send sample message (called from HTML)
 */
function sendSampleMessage(message) {
    if (messageInput) {
        messageInput.value = message;
        adjustTextareaHeight();
        setTimeout(() => sendMessage(), 500);
    }
}

/**
 * ✏️ Edit chat title
 */
async function editChatTitle() {
    const currentTitle = chatTitleElement ? chatTitleElement.textContent : 'Chat';
    const newTitle = prompt('Enter new chat title:', currentTitle);
    
    if (!newTitle || newTitle.trim() === currentTitle) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE}/${currentChatId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ title: newTitle.trim() })
        });
        
        if (response.ok) {
            document.title = `${newTitle.trim()} - ChatGPT Clone`;
            if (chatTitleElement) {
                chatTitleElement.textContent = newTitle.trim();
            }
            
            if (window.loadChats) {
                window.loadChats();
            }
        }
    } catch (error) {
        console.error('Error updating chat title:', error);
        showErrorMessage('Failed to update chat title');
    }
}

/**
 * 🛡️ HTML escape utility
 */
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * 🕒 Format message time
 */
function formatMessageTime(dateString) {
    const date = new Date(dateString);
    return date.toLocaleTimeString('en-US', { 
        hour: '2-digit', 
        minute: '2-digit',
        hour12: true 
    });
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

// 🌐 Global function exports
window.sendMessage = sendMessage;
window.sendSampleMessage = sendSampleMessage;
window.editChatTitle = editChatTitle;
window.adjustTextareaHeight = adjustTextareaHeight;
window.handleKeyDown = handleKeyDown;
window.copyMessage = copyMessage;
window.showMessageInfo = showMessageInfo;
window.createNewChat = createNewChat;
window.loadChats = loadChats;
window.openChatFromSidebar = openChatFromSidebar;
window.deleteChatFromSidebar = deleteChatFromSidebar;
window.toggleSidebar = toggleSidebar;

// 🚀 Ready message
console.log('💬 Modern Chat Interface JavaScript loaded successfully!');
