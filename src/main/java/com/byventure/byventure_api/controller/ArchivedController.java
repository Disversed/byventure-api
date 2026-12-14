package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.request.CreateArchivedRequest;
import com.byventure.byventure_api.dto.response.ArchivedResponse;
import com.byventure.byventure_api.service.ArchivedService;
import com.byventure.byventure_api.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/archived")
public class ArchivedController {

    private final ArchivedService archivedService;
    private final AuthService authService;

    public ArchivedController(ArchivedService archivedService, AuthService authService) {
        this.archivedService = archivedService;
        this.authService = authService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArchivedResponse createArchived(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @Valid @RequestBody CreateArchivedRequest request) {
        Long userId = authService.currentUser(authorizationHeader).id();
        return archivedService.createArchived(userId, request);
    }

    @GetMapping("/user/{userId}")
    public List<ArchivedResponse> getUserArchived(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @PathVariable Long userId) {
        Long currentUserId = authService.currentUser(authorizationHeader).id();
        return archivedService.getUserArchived(currentUserId, userId);
    }

    @DeleteMapping("/{travelId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteArchived(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @PathVariable Long travelId) {
        Long userId = authService.currentUser(authorizationHeader).id();
        archivedService.deleteArchived(userId, travelId);
    }
}
