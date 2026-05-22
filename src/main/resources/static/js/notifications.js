document.addEventListener('DOMContentLoaded', function() {
    var eventSource = new EventSource('/notifications/subscribe');

    eventSource.addEventListener('notification', function(event) {
        showNotification(event.data);
    });

    eventSource.addEventListener('connected', function() {
        console.log('SSE connected');
    });

    eventSource.onerror = function() {
        console.log('SSE error, reconnecting...');
    };

    subscribeToPush();
});

function showNotification(text) {
    var popup = document.getElementById('notification-popup');
    if (!popup) {
        popup = document.createElement('div');
        popup.id = 'notification-popup';
        popup.className = 'notification-popup';
        document.body.appendChild(popup);
    }
    popup.textContent = text;
    popup.style.display = 'block';

    setTimeout(function() {
        popup.style.display = 'none';
    }, 8000);
}

function subscribeToPush() {
    if (!('Notification' in window) || !('serviceWorker' in navigator)) return;

    Notification.requestPermission().then(function(permission) {
        if (permission !== 'granted') return;

        navigator.serviceWorker.ready.then(function(reg) {
            fetch('/api/push/public-key').then(function(res) {
                return res.json();
            }).then(function(data) {
                var vapidKey = urlBase64ToUint8Array(data.publicKey);
                return reg.pushManager.subscribe({
                    userVisibleOnly: true,
                    applicationServerKey: vapidKey
                });
            }).then(function(sub) {
                var subJson = sub.toJSON();
                fetch('/api/push/subscribe', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        endpoint: subJson.endpoint,
                        p256dh: subJson.keys.p256dh,
                        auth: subJson.keys.auth
                    })
                });
            }).catch(function(e) {
                console.log('Push subscription failed:', e);
            });
        });
    });
}

function urlBase64ToUint8Array(base64String) {
    var padding = '='.repeat((4 - base64String.length % 4) % 4);
    var base64 = (base64String + padding).replace(/-/g, '+').replace(/_/g, '/');
    var rawData = atob(base64);
    var output = new Uint8Array(rawData.length);
    for (var i = 0; i < rawData.length; ++i) {
        output[i] = rawData.charCodeAt(i);
    }
    return output;
}
