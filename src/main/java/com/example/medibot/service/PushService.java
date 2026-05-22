package com.example.medibot.service;

import com.example.medibot.entity.PushSubscription;
import com.example.medibot.entity.User;
import com.example.medibot.repository.PushSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.Subscription;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PushService {

    private final PushSubscriptionRepository subscriptionRepository;
    private final VapidKeyService vapidKeyService;

    @Transactional
    public void subscribe(User user, String endpoint, String p256dh, String auth) {
        subscriptionRepository.deleteByUserId(user.getId());
        PushSubscription sub = new PushSubscription();
        sub.setUser(user);
        sub.setEndpoint(endpoint);
        sub.setP256dh(p256dh);
        sub.setAuth(auth);
        subscriptionRepository.save(sub);
        log.info("Push subscription saved for user {}", user.getId());
    }

    @Transactional(readOnly = true)
    public void sendNotification(Long userId, String text) {
        List<PushSubscription> subs = subscriptionRepository.findByUserId(userId);
        if (subs.isEmpty()) return;

        PushSubscription sub = subs.get(0);
        try {
            Subscription subscription = new Subscription(sub.getEndpoint(),
                    new Subscription.Keys(sub.getP256dh(), sub.getAuth()));

            nl.martijndwars.webpush.PushService pushService =
                    new nl.martijndwars.webpush.PushService()
                            .setPublicKey(vapidKeyService.getPublicKeyBase64())
                            .setPrivateKey(vapidKeyService.getPrivateKeyBase64())
                            .setSubject("mailto:medibot@localhost");

            org.apache.http.HttpResponse response = pushService.send(
                    new Notification(subscription, text));

            int status = response.getStatusLine().getStatusCode();
            if (status == 410) {
                subscriptionRepository.delete(sub);
                log.info("Removed expired push subscription for user {}", userId);
            } else if (status >= 200 && status < 300) {
                log.debug("Push sent to user {}, status {}", userId, status);
            } else {
                log.warn("Push send failed for user {}, status {}", userId, status);
            }
        } catch (Exception e) {
            log.warn("Failed to send push to user {}: {}", userId, e.getMessage());
        }
    }
}
