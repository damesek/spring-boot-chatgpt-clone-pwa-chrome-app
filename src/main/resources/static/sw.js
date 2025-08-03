// 🚀 ChatGPT Clone - Service Worker
// Enhanced PWA support with offline functionality

const CACHE_NAME = 'chatgpt-clone-v2.1';
const urlsToCache = [
    '/',
    '/chat.html',
    '/offline.html',
    '/manifest.json',
    '/js/app.js',
    '/js/chat.js',
    '/js/utils.js',
    // Tailwind CSS (from CDN)
    'https://cdn.tailwindcss.com',
    // FontAwesome
    'https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css'
];

// Install event - cache resources
self.addEventListener('install', (event) => {
    console.log('🔧 Service Worker installing...');
    event.waitUntil(
        caches.open(CACHE_NAME)
            .then((cache) => {
                console.log('📦 Caching app shell');
                return cache.addAll(urlsToCache);
            })
            .then(() => {
                console.log('✅ Service Worker installed successfully');
                return self.skipWaiting();
            })
            .catch((error) => {
                console.error('❌ Service Worker install failed:', error);
            })
    );
});

// Activate event - clean up old caches
self.addEventListener('activate', (event) => {
    console.log('🎯 Service Worker activating...');
    event.waitUntil(
        caches.keys().then((cacheNames) => {
            return Promise.all(
                cacheNames.map((cacheName) => {
                    if (cacheName !== CACHE_NAME) {
                        console.log('🗑️ Deleting old cache:', cacheName);
                        return caches.delete(cacheName);
                    }
                })
            );
        }).then(() => {
            console.log('✅ Service Worker activated');
            return self.clients.claim();
        })
    );
});

// Fetch event - serve from cache, fallback to network
self.addEventListener('fetch', (event) => {
    // Skip non-GET requests
    if (event.request.method !== 'GET') {
        return;
    }

    // Skip API calls - always go to network
    if (event.request.url.includes('/api/')) {
        event.respondWith(
            fetch(event.request).catch(() => {
                return new Response(
                    JSON.stringify({ 
                        error: 'Network unavailable', 
                        message: 'Please check your internet connection' 
                    }),
                    {
                        status: 503,
                        statusText: 'Service Unavailable',
                        headers: { 'Content-Type': 'application/json' }
                    }
                );
            })
        );
        return;
    }

    event.respondWith(
        caches.match(event.request)
            .then((response) => {
                // Return from cache if available
                if (response) {
                    console.log('📦 Serving from cache:', event.request.url);
                    return response;
                }

                // Otherwise fetch from network
                return fetch(event.request).then((response) => {
                    // Don't cache if not a valid response
                    if (!response || response.status !== 200 || response.type !== 'basic') {
                        return response;
                    }

                    // Clone the response
                    const responseToCache = response.clone();

                    caches.open(CACHE_NAME)
                        .then((cache) => {
                            cache.put(event.request, responseToCache);
                        });

                    return response;
                });
            })
            .catch(() => {
                // Serve offline page for navigation requests
                if (event.request.destination === 'document') {
                    return caches.match('/offline.html');
                }
                
                // For other requests, return a generic offline response
                return new Response(
                    'Offline - Content not available',
                    {
                        status: 503,
                        statusText: 'Service Unavailable',
                        headers: { 'Content-Type': 'text/plain' }
                    }
                );
            })
    );
});

// Background sync for offline messages (future feature)
self.addEventListener('sync', (event) => {
    if (event.tag === 'background-sync-messages') {
        console.log('🔄 Background sync: messages');
        event.waitUntil(syncMessages());
    }
});

// Push notifications (future feature)
self.addEventListener('push', (event) => {
    console.log('📬 Push notification received');
    
    const options = {
        body: event.data ? event.data.text() : 'New message available',
        icon: '/icon-192x192.png',
        badge: '/badge-72x72.png',
        tag: 'chatgpt-clone-notification',
        actions: [
            {
                action: 'open',
                title: 'Open Chat'
            },
            {
                action: 'close',
                title: 'Dismiss'
            }
        ]
    };

    event.waitUntil(
        self.registration.showNotification('ChatGPT Clone', options)
    );
});

// Handle notification clicks
self.addEventListener('notificationclick', (event) => {
    console.log('🔔 Notification clicked:', event.action);
    
    event.notification.close();

    if (event.action === 'open') {
        event.waitUntil(
            clients.openWindow('/')
        );
    }
});

// Helper function for background sync
async function syncMessages() {
    try {
        // This would sync offline messages when connection is restored
        console.log('🔄 Syncing offline messages...');
        // Implementation would go here
        return Promise.resolve();
    } catch (error) {
        console.error('❌ Failed to sync messages:', error);
        throw error;
    }
}

console.log('🎯 ChatGPT Clone Service Worker loaded successfully!');
