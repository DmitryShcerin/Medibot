package com.example.medibot.controller;

import com.example.medibot.service.IntakeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/intake")
@RequiredArgsConstructor
public class IntakeController {

    private final IntakeService intakeService;

    @PostMapping("/{id}/take")
    public String take(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        intakeService.markAsTaken(id);
        redirectAttributes.addFlashAttribute("success", "Принято");
        return "redirect:/history";
    }
}
