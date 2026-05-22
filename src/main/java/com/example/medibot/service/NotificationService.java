package com.example.medibot.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final PushService pushService;
    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long userId) {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        emitters.put(userId, emitter);

        emitter.onCompletion(() -> emitters.remove(userId));
        emitter.onTimeout(() -> emitters.remove(userId));
        emitter.onError(e -> emitters.remove(userId));

        try {
            emitter.send(SseEmitter.event().name("connected").data("ok"));
        } catch (IOException e) {
            emitters.remove(userId);
        }

        log.debug("User {} subscribed to SSE", userId);
        return emitter;
    }

    public void unsubscribe(Long userId) {
        SseEmitter emitter = emitters.remove(userId);
        if (emitter != null) {
            emitter.complete();
        }
    }

    public void sendNotification(Long userId, String text) {
        SseEmitter emitter = emitters.get(userId);
        if (emitter == null) {
            log.debug("User {} not connected, sending push only", userId);
        } else {
            try {
                emitter.send(SseEmitter.event().name("notification").data(text));
                log.debug("Sent notification to user {}", userId);
            } catch (IOException e) {
                emitters.remove(userId);
                log.warn("Failed to send SSE to user {}, removed emitter", userId);
            }
        }
        pushService.sendNotification(userId, text);
    }
}
