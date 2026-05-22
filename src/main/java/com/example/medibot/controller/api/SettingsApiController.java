package com.example.medibot.controller.api;

import com.example.medibot.dto.SettingsResponse;
import com.example.medibot.dto.UpdateSettingsRequest;
import com.example.medibot.entity.User;
import com.example.medibot.entity.UserSettings;
import com.example.medibot.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
public class SettingsApiController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<SettingsResponse> getSettings(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(SettingsResponse.from(user.getSettings()));
    }

    @PutMapping
    public ResponseEntity<?> updateSettings(@AuthenticationPrincipal User user,
                                            @RequestBody UpdateSettingsRequest request) {
        try {
            UserSettings settings = user.getSettings();
            settings.setMorningTime(LocalTime.parse(request.getMorningTime(), DateTimeFormatter.ofPattern("HH:mm")));
            settings.setAfternoonTime(LocalTime.parse(request.getAfternoonTime(), DateTimeFormatter.ofPattern("HH:mm")));
            settings.setEveningTime(LocalTime.parse(request.getEveningTime(), DateTimeFormatter.ofPattern("HH:mm")));
            userService.updateSettings(settings);
            return ResponseEntity.ok(SettingsResponse.from(settings));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Неверный формат времени. Используйте ЧЧ:ММ");
        }
    }
}
