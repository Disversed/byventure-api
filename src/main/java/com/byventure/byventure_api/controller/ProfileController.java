package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.request.UpdateProfileRequest;
import com.byventure.byventure_api.dto.response.UserResponse;
import com.byventure.byventure_api.entity.User;
import com.byventure.byventure_api.exception.ApiException;
import com.byventure.byventure_api.mapper.UserMapper;
import com.byventure.byventure_api.repository.UserRepository;
import com.byventure.byventure_api.service.AuthService;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public ProfileController(AuthService authService,
                             UserRepository userRepository,
                             UserMapper userMapper) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @PutMapping
    public UserResponse updateProfile(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @RequestBody UpdateProfileRequest request) {
        Long userId = authService.currentUser(authorizationHeader).id();
        User user = userRepository.findById(userId)
                .orElseThrow(ApiException::unauthorized);
        user.updateProfile(request.displayName().trim(), request.avatarUrl());
        userRepository.save(user);
        return userMapper.toResponse(user);
    }
}
