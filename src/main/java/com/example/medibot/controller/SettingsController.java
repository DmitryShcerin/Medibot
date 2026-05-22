package com.example.medibot.controller;

import com.example.medibot.entity.User;
import com.example.medibot.entity.UserSettings;
import com.example.medibot.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/settings")
@RequiredArgsConstructor
public class SettingsController {

    private final UserService userService;

    private User getUser(UserDetails userDetails) {
        return userService.findByUsername(userDetails.getUsername()).orElseThrow();
    }

    @GetMapping
    public String settings(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getUser(userDetails);
        model.addAttribute("settings", user.getSettings());
        model.addAttribute("activeTab", "settings");
        return "settings";
    }

    @PostMapping
    public String updateSettings(@AuthenticationPrincipal UserDetails userDetails,
                                  @RequestParam String morningTime,
                                  @RequestParam String afternoonTime,
                                  @RequestParam String eveningTime,
                                  RedirectAttributes redirectAttributes) {
        if (!morningTime.matches("^([01]\\d|2[0-3]):([0-5]\\d)$") ||
            !afternoonTime.matches("^([01]\\d|2[0-3]):([0-5]\\d)$") ||
            !eveningTime.matches("^([01]\\d|2[0-3]):([0-5]\\d)$")) {
            redirectAttributes.addFlashAttribute("error", "Неверный формат времени. Используйте ЧЧ:ММ");
            return "redirect:/settings";
        }

        User user = getUser(userDetails);
        UserSettings settings = user.getSettings();
        settings.setMorningTime(LocalTime.parse(morningTime, DateTimeFormatter.ofPattern("HH:mm")));
        settings.setAfternoonTime(LocalTime.parse(afternoonTime, DateTimeFormatter.ofPattern("HH:mm")));
        settings.setEveningTime(LocalTime.parse(eveningTime, DateTimeFormatter.ofPattern("HH:mm")));
        userService.updateSettings(settings);

        redirectAttributes.addFlashAttribute("success", "Настройки сохранены");
        return "redirect:/settings";
    }
}
