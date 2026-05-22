package com.example.medibot.controller.api;

import com.example.medibot.entity.User;
import com.example.medibot.service.PushService;
import com.example.medibot.service.UserService;
import com.example.medibot.service.VapidKeyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/push")
@RequiredArgsConstructor
public class PushApiController {

    private final PushService pushService;
    private final UserService userService;
    private final VapidKeyService vapidKeyService;

    @GetMapping("/public-key")
    public ResponseEntity<Map<String, String>> getPublicKey() {
        return ResponseEntity.ok(Map.of("publicKey", vapidKeyService.getPublicKeyBase64()));
    }

    @PostMapping("/subscribe")
    public ResponseEntity<?> subscribe(@AuthenticationPrincipal UserDetails userDetails,
                                        @RequestBody Map<String, String> body) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        pushService.subscribe(user, body.get("endpoint"), body.get("p256dh"), body.get("auth"));
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
