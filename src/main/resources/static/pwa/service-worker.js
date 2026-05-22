const CACHE_NAME = 'medibot-v2';
const STATIC_ASSETS = [
    '/',
    '/css/style.css',
    '/js/notifications.js',
    '/pwa/manifest.json',
    '/pwa/icon-192.png',
    '/pwa/icon-512.png'
];

self.addEventListener('install', (event) => {
    self.skipWaiting();
    event.waitUntil(
        caches.open(CACHE_NAME).then((cache) => cache.addAll(STATIC_ASSETS))
    );
});

self.addEventListener('activate', (event) => {
    event.waitUntil(
        caches.keys().then((names) =>
            Promise.all(names.filter((n) => n !== CACHE_NAME).map((n) => caches.delete(n)))
        )
    );
});

self.addEventListener('fetch', (event) => {
    if (event.request.method !== 'GET') return;
    event.respondWith(
        caches.match(event.request).then((cached) => {
            var fetchPromise = fetch(event.request).then((response) => {
                if (response && response.ok && response.type === 'basic') {
                    var clone = response.clone();
                    caches.open(CACHE_NAME).then((cache) => cache.put(event.request, clone));
                }
                return response;
            }).catch(() => cached);
            return cached || fetchPromise;
        })
    );
});

self.addEventListener('push', (event) => {
    var data = event.data ? event.data.json() : { title: 'MediBot', body: 'Напоминание' };
    event.waitUntil(
        self.registration.showNotification(data.title || 'MediBot', {
            body: data.body || 'Напоминание о приёме лекарств',
            icon: '/pwa/icon-192.png',
            badge: '/pwa/icon-192.png',
            vibrate: [200, 100, 200],
            requireInteraction: true
        })
    );
});

self.addEventListener('notificationclick', (event) => {
    event.notification.close();
    event.waitUntil(clients.openWindow('/'));
});
