package com.example.medibot.controller.api;

import com.example.medibot.config.JwtService;
import com.example.medibot.dto.*;
import com.example.medibot.entity.User;
import com.example.medibot.service.PasswordValidator;
import com.example.medibot.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthApiController {

    private final UserService userService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        var userOpt = userService.findByUsername(request.getUsername());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiError("Неверное имя пользователя или пароль"));
        }

        User user = userOpt.get();
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiError("Неверное имя пользователя или пароль"));
        }

        String token = jwtService.generateToken(user.getUsername());
        return ResponseEntity.ok(new AuthResponse(token, user.getUsername()));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (request.getUsername().length() < 3) {
            return ResponseEntity.badRequest()
                    .body(new ApiError("Имя пользователя должно быть не менее 3 символов"));
        }
        if (!PasswordValidator.isValid(request.getPassword())) {
            return ResponseEntity.badRequest()
                    .body(new ApiError("Пароль: " + PasswordValidator.getRequirements()));
        }

        try {
            User user = userService.registerUser(request.getUsername(), request.getPassword());
            String token = jwtService.generateToken(user.getUsername());
            return ResponseEntity.ok(new AuthResponse(token, user.getUsername()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ApiError(e.getMessage()));
        }
    }
}
