package com.example.medibot.service;

import java.util.regex.Pattern;

public class PasswordValidator {

    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()_+=\\-\\[\\]{}|;:',.<>?/~`]).{8,}$"
    );

    public static boolean isValid(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    public static String getRequirements() {
        return "минимум 8 символов, латиница, заглавные и строчные буквы, хотя бы один спецсимвол (!@#$%^&*...)";
    }
}
