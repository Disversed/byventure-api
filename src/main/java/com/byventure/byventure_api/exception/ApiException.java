package com.byventure.byventure_api.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String code;
    private final Map<String, String> fieldErrors;

    public ApiException(HttpStatus status, String code, String message, Map<String, String> fieldErrors) {
        super(message);
        this.status = status;
        this.code = code;
        this.fieldErrors = fieldErrors == null ? Map.of() : Map.copyOf(fieldErrors);
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }

    public static ApiException validation(Map<String, String> fieldErrors) {
        return new ApiException(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "Проверьте правильность заполнения полей",
                fieldErrors
        );
    }

    public static ApiException usernameTaken() {
        String message = "Это имя пользователя уже занято";
        return new ApiException(
                HttpStatus.CONFLICT,
                "USERNAME_TAKEN",
                message,
                Map.of("username", message)
        );
    }

    public static ApiException contactTaken() {
        String message = "Аккаунт с таким телефоном или email уже существует";
        return new ApiException(
                HttpStatus.CONFLICT,
                "CONTACT_TAKEN",
                message,
                Map.of("contact", message)
        );
    }

    public static ApiException invalidCredentials() {
        return new ApiException(
                HttpStatus.UNAUTHORIZED,
                "INVALID_CREDENTIALS",
                "Неверное имя пользователя или пароль",
                Map.of()
        );
    }

    public static ApiException unauthorized() {
        return new ApiException(
                HttpStatus.UNAUTHORIZED,
                "UNAUTHORIZED",
                "Требуется авторизация",
                Map.of()
        );
    }

    public static ApiException forbidden(String message) {
        return new ApiException(
                HttpStatus.FORBIDDEN,
                "FORBIDDEN",
                message,
                Map.of()
        );
    }

    public static ApiException notFound(String code, String message) {
        return new ApiException(
                HttpStatus.NOT_FOUND,
                code,
                message,
                Map.of()
        );
    }

    public static ApiException conflict(String code, String message) {
        return new ApiException(
                HttpStatus.CONFLICT,
                code,
                message,
                Map.of()
        );
    }

    public static ApiException validation(String field, String message) {
        return new ApiException(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "Проверьте правильность заполнения полей",
                Map.of(field, message)
        );
    }
}
