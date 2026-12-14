package com.byventure.byventure_api.service;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class AuthValidator {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{3,30}$");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{10,15}$");

    private static final int CONTACT_MAX_LENGTH = 254;
    private static final int PASSWORD_MIN_LENGTH = 8;
    private static final int PASSWORD_MAX_LENGTH = 64;

    public String normalizeUsername(String raw) {
        return raw == null ? "" : raw.trim();
    }


//   email приводим к trim + lowercase, телефон - убираются пробелы, дефисы и скобки, сохраняя "+".
    public String normalizeContact(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.contains("@")) {
            return trimmed.toLowerCase(Locale.ROOT);
        }
        return trimmed.replaceAll("[\\s\\u00A0\\-()]", "");
    }

    public void validateUsername(String username, Map<String, String> errors) {
        if (username.isEmpty()) {
            errors.put("username", "Введите имя пользователя");
        } else if (!USERNAME_PATTERN.matcher(username).matches()) {
            errors.put("username",
                    "Имя пользователя должно содержать от 3 до 30 символов: латинские буквы, цифры и _");
        }
    }

    public void validateContact(String contact, Map<String, String> errors) {
        if (contact.isEmpty()) {
            errors.put("contact", "Введите телефон или email");
        } else if (contact.length() > CONTACT_MAX_LENGTH) {
            errors.put("contact", "Телефон или email слишком длинный");
        } else if (contact.contains("@")) {
            if (!EMAIL_PATTERN.matcher(contact).matches()) {
                errors.put("contact", "Введите корректный телефон или email");
            }
        } else if (!PHONE_PATTERN.matcher(contact).matches()) {
            errors.put("contact", "Введите корректный телефон или email");
        }
    }

    public void validatePassword(String password, Map<String, String> errors) {
        String value = password == null ? "" : password;
        if (value.length() < PASSWORD_MIN_LENGTH || value.length() > PASSWORD_MAX_LENGTH) {
            errors.put("password",
                    "Пароль должен содержать от " + PASSWORD_MIN_LENGTH + " до "
                            + PASSWORD_MAX_LENGTH + " символов");
            return;
        }

        List<String> missing = new ArrayList<>();
        if (!hasLatinLetters(value)) {
            missing.add("латинские буквы");
        }
        if (!hasDigits(value)) {
            missing.add("цифры");
        }
        if (!hasSpecialSymbols(value)) {
            missing.add("специальные символы");
        }

        if (!missing.isEmpty()) {
            errors.put("password", "Пароль должен содержать: " + String.join(", ", missing));
        }
    }

    private boolean hasLatinLetters(String password) {
        boolean hasLatin = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLetter(c)) {
                boolean latin = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
                if (!latin) {
                    return false;
                }
                hasLatin = true;
            }
        }
        return hasLatin;
    }

    private boolean hasDigits(String password) {
        for (int i = 0; i < password.length(); i++) {
            if (Character.isDigit(password.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean hasSpecialSymbols(String password) {
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (!Character.isLetterOrDigit(c) && !Character.isWhitespace(c)) {
                return true;
            }
        }
        return false;
    }
}
