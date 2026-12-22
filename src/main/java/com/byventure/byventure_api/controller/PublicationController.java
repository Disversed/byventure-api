package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.request.CreatePublicationRequest;
import com.byventure.byventure_api.dto.response.PageResponse;
import com.byventure.byventure_api.dto.response.PublicationResponse;
import com.byventure.byventure_api.service.AuthService;
import com.byventure.byventure_api.service.PublicationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/publications")
public class PublicationController {

    private final PublicationService publicationService;
    private final AuthService authService;

    public PublicationController(PublicationService publicationService, AuthService authService) {
        this.publicationService = publicationService;
        this.authService = authService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PublicationResponse createPublication(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @Valid @RequestBody CreatePublicationRequest request) {
        Long userId = authService.currentUser(authorizationHeader).id();
        return publicationService.createPublication(userId, request);
    }

    @GetMapping
    public PageResponse<PublicationResponse> getFeed(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Номер страницы не может быть отрицательным") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "Размер страницы должен быть не меньше 1")
            @Max(value = 50, message = "Размер страницы должен быть не больше 50") int size) {
        Long currentUserId = authService.currentUser(authorizationHeader).id();
        return publicationService.getFeed(page, size, currentUserId);
    }

    @GetMapping("/{id}")
    public PublicationResponse getPublication(@PathVariable Long id) {
        return publicationService.getPublication(id);
    }

    @GetMapping("/user/{userId}")
    public List<PublicationResponse> getUserPublications(
            @PathVariable Long userId) {
        return publicationService.getUserPublications(userId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePublication(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @PathVariable Long id) {
        Long userId = authService.currentUser(authorizationHeader).id();
        publicationService.deletePublication(userId, id);
    }
}
