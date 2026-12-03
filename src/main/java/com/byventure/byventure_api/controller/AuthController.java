package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.request.CheckAvailabilityRequest;
import com.byventure.byventure_api.dto.request.LoginRequest;
import com.byventure.byventure_api.dto.request.RegisterRequest;
import com.byventure.byventure_api.dto.response.AuthResponse;
import com.byventure.byventure_api.dto.response.CheckAvailabilityResponse;
import com.byventure.byventure_api.dto.response.UserResponse;
import com.byventure.byventure_api.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/check-availability")
    public CheckAvailabilityResponse checkAvailability(@RequestBody CheckAvailabilityRequest request) {
        return authService.checkAvailability(request);
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

//    ../me не будет использоваться, мы так решили, что будет схема работы:
//    • Токен на телефоне — это локальный признак «пользователь уже входил».
//    • Главный экран открывается сразу, без предварительного /me.
//    • Когда экран загружает данные, он отправляет токен.
//    • Сервер на каждом таком запросе проверяет токен.
//    • Если сервер сказал 401 UNAUTHORIZED — значит токен невалиден/отозван. Тогда:
//      ◦ удаляем токен и сохранённого пользователя;
//      ◦ показываем экран входа.
//    • Если интернета нет или сервер вернул 500 — это не повод разлогинивать. Показываем «Нет соединения» / «Ошибка» и кнопку «Повторить».
    @GetMapping("/me")
    public UserResponse me(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return authService.currentUser(authorization);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        authService.logout(authorization);
        return ResponseEntity.noContent().build();
    }
}
