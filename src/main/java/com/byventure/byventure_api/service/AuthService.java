package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.request.CheckAvailabilityRequest;
import com.byventure.byventure_api.dto.request.LoginRequest;
import com.byventure.byventure_api.dto.request.RegisterRequest;
import com.byventure.byventure_api.dto.response.AuthResponse;
import com.byventure.byventure_api.dto.response.CheckAvailabilityResponse;
import com.byventure.byventure_api.dto.response.UserResponse;
import com.byventure.byventure_api.entity.AuthSession;
import com.byventure.byventure_api.entity.User;
import com.byventure.byventure_api.exception.ApiException;
import com.byventure.byventure_api.mapper.UserMapper;
import com.byventure.byventure_api.repository.AuthSessionRepository;
import com.byventure.byventure_api.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final AuthSessionRepository authSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final AuthValidator authValidator;
    private final UserMapper userMapper;

    public AuthService(UserRepository userRepository,
                       AuthSessionRepository authSessionRepository,
                       PasswordEncoder passwordEncoder,
                       TokenService tokenService,
                       AuthValidator authValidator,
                       UserMapper userMapper) {
        this.userRepository = userRepository;
        this.authSessionRepository = authSessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.authValidator = authValidator;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public CheckAvailabilityResponse checkAvailability(CheckAvailabilityRequest request) {
        if (request == null) {
            throw ApiException.validation(Map.of());
        }

        String username = authValidator.normalizeUsername(request.username());
        String contact = authValidator.normalizeContact(request.contact());

        Map<String, String> errors = new LinkedHashMap<>();
        authValidator.validateUsername(username, errors);
        authValidator.validateContact(contact, errors);
        if (!errors.isEmpty()) {
            throw ApiException.validation(errors);
        }

        return new CheckAvailabilityResponse(
                !userRepository.existsByUsernameIgnoreCase(username),
                !userRepository.existsByContactIgnoreCase(contact)
        );
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request == null) {
            throw ApiException.validation(Map.of());
        }

        String username = authValidator.normalizeUsername(request.username());
        String contact = authValidator.normalizeContact(request.contact());
        String password = request.password();

        Map<String, String> errors = new LinkedHashMap<>();
        authValidator.validateUsername(username, errors);
        authValidator.validateContact(contact, errors);
        authValidator.validatePassword(password, errors);
        if (!errors.isEmpty()) {
            throw ApiException.validation(errors);
        }

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw ApiException.usernameTaken();
        }
        if (userRepository.existsByContactIgnoreCase(contact)) {
            throw ApiException.contactTaken();
        }

        User user = new User(username, contact, passwordEncoder.encode(password), null);
        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw mapDuplicateException(ex);
        }

        return createSession(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        if (request == null) {
            throw ApiException.validation(Map.of());
        }

        String username = authValidator.normalizeUsername(request.username());
        String password = request.password();

        Map<String, String> errors = new LinkedHashMap<>();
        authValidator.validateUsername(username, errors);
        validateLoginPassword(password, errors);
        if (!errors.isEmpty()) {
            throw ApiException.validation(errors);
        }

        User user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(ApiException::invalidCredentials);

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw ApiException.invalidCredentials();
        }

        return createSession(user);
    }

    @Transactional
    public void logout(String authorizationHeader) {
        AuthSession session = findSession(authorizationHeader);
        authSessionRepository.delete(session);
    }

//  me
    @Transactional(readOnly = true)
    public UserResponse currentUser(String authorizationHeader) {
        AuthSession session = findSession(authorizationHeader);
        return userMapper.toResponse(session.getUser());
    }

//  используется и при регистрации и при логине
    private AuthResponse createSession(User user) {
        String token = tokenService.generateToken();
        authSessionRepository.save(new AuthSession(user, tokenService.hash(token)));
        return AuthResponse.bearer(token, userMapper.toResponse(user));
    }

//  ищет сессию по заголовку с токеном "Bearer токен"
//  (вычленяем сам токен из заголовка и от него потом берем hash)
    private AuthSession findSession(String authorizationHeader) {
        String token = extractToken(authorizationHeader);
        return authSessionRepository.findByTokenHash(tokenService.hash(token))
                .orElseThrow(ApiException::unauthorized);
    }

//  извлекает токен из "Bearer токен"
    private String extractToken(String authorizationHeader) {
        if (authorizationHeader == null) {
            throw ApiException.unauthorized();
        }

        int space = authorizationHeader.indexOf(' ');
        if (space <= 0 || !authorizationHeader.substring(0, space).equalsIgnoreCase("Bearer")) {
            throw ApiException.unauthorized();
        }

        String token = authorizationHeader.substring(space + 1).trim();
        if (token.isEmpty()) {
            throw ApiException.unauthorized();
        }
        return token;
    }

    private void validateLoginPassword(String password, Map<String, String> errors) {
        if (password == null || password.isBlank()) {
            errors.put("password", "Введите пароль");
        } else if (password.length() > 64) {
            errors.put("password", "Пароль слишком длинный");
        }
    }

//  перевод исключения из БД (ругается, что пихаю одинаковые данные в уникальные поля) на нормальный язык
    private ApiException mapDuplicateException(DataIntegrityViolationException ex) {
        String message = String.valueOf(ex.getMostSpecificCause().getMessage()).toLowerCase(Locale.ROOT);
        if (message.contains("uq_users_username")) {
            return ApiException.usernameTaken();
        }
        if (message.contains("uq_users_contact")) {
            return ApiException.contactTaken();
        }
        throw ex;
    }
}
