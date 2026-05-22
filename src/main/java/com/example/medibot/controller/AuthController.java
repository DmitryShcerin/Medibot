package com.example.medibot.controller;

import com.example.medibot.service.PasswordValidator;
import com.example.medibot.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           RedirectAttributes redirectAttributes) {
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Пароли не совпадают");
            return "redirect:/register";
        }
        if (username.length() < 3) {
            redirectAttributes.addFlashAttribute("error", "Имя пользователя должно быть не менее 3 символов");
            return "redirect:/register";
        }
        if (!PasswordValidator.isValid(password)) {
            redirectAttributes.addFlashAttribute("error", "Пароль: " + PasswordValidator.getRequirements());
            return "redirect:/register";
        }

        try {
            userService.registerUser(username, password);
            redirectAttributes.addFlashAttribute("success", "Регистрация успешна. Войдите в систему.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String resetPassword(@RequestParam String username,
                                 @RequestParam String password,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Пароли не совпадают");
            return "redirect:/forgot-password";
        }
        if (!PasswordValidator.isValid(password)) {
            redirectAttributes.addFlashAttribute("error", "Пароль: " + PasswordValidator.getRequirements());
            return "redirect:/forgot-password";
        }

        try {
            userService.resetPassword(username, password);
            redirectAttributes.addFlashAttribute("success", "Пароль сброшен. Войдите с новым паролем.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/forgot-password";
        }
    }
}
