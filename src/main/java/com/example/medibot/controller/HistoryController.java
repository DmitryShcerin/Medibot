package com.example.medibot.controller;

import com.example.medibot.entity.User;
import com.example.medibot.service.IntakeService;
import com.example.medibot.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HistoryController {

    private final UserService userService;
    private final IntakeService intakeService;

    @GetMapping("/history")
    public String history(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        model.addAttribute("records", intakeService.getAllRecords(user.getId()));
        model.addAttribute("today", intakeService.getTodayRecords(user.getId()));
        model.addAttribute("activeTab", "history");
        return "history";
    }
}
