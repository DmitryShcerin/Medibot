package com.example.medibot.service;

import com.example.medibot.entity.User;
import com.example.medibot.entity.UserSettings;
import com.example.medibot.repository.UserRepository;
import com.example.medibot.repository.UserSettingsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserSettingsRepository userSettingsRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User registerUser(String username, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user = userRepository.save(user);

        UserSettings settings = new UserSettings();
        settings.setUser(user);
        settings.setMorningTime(LocalTime.of(8, 0));
        settings.setAfternoonTime(LocalTime.of(13, 0));
        settings.setEveningTime(LocalTime.of(19, 0));
        userSettingsRepository.save(settings);
        user.setSettings(settings);

        log.info("Registered new user: username={}", username);
        return user;
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional
    public void updateSettings(UserSettings settings) {
        userSettingsRepository.save(settings);
    }

    @Transactional
    public void resetPassword(String username, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден: " + username));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("Password reset for user: {}", username);
    }
}
