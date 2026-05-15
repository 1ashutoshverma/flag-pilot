package com.flagpilot.flagpilot_server.utils;

public class PasswordValidator {

    private static final String PATTERN = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\,.<>?/]).{8,}$";
    private static final String INVALID_CHARS = "\" ";

    public static void validate(String password) {
        if (password == null || password.isEmpty()) {
            throw new RuntimeException("Password cannot be empty");
        }

        for (char c : INVALID_CHARS.toCharArray()) {
            if (password.contains(String.valueOf(c))) {
                throw new RuntimeException("Password cannot contain spaces or double quotes");
            }
        }

        if (!password.matches(PATTERN)) {
            throw new RuntimeException("Password must contain at least 1 uppercase letter, 1 lowercase letter, 1 number, 1 special character and be at least 8 characters long");
        }
    }
}
