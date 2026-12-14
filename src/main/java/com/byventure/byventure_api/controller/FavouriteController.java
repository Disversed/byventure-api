package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.request.CreateFavouriteRequest;
import com.byventure.byventure_api.dto.response.FavouriteResponse;
import com.byventure.byventure_api.service.AuthService;
import com.byventure.byventure_api.service.FavouriteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/favourites")
public class FavouriteController {

    private final FavouriteService favouriteService;
    private final AuthService authService;

    public FavouriteController(FavouriteService favouriteService, AuthService authService) {
        this.favouriteService = favouriteService;
        this.authService = authService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FavouriteResponse createFavourite(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @Valid @RequestBody CreateFavouriteRequest request) {
        Long userId = authService.currentUser(authorizationHeader).id();
        return favouriteService.createFavourite(userId, request);
    }

    @GetMapping("/user/{userId}")
    public List<FavouriteResponse> getUserFavourites(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @PathVariable Long userId) {
        Long currentUserId = authService.currentUser(authorizationHeader).id();
        return favouriteService.getUserFavourites(currentUserId, userId);
    }

    @DeleteMapping("/{publicationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFavourite(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @PathVariable Long publicationId) {
        Long userId = authService.currentUser(authorizationHeader).id();
        favouriteService.deleteFavourite(userId, publicationId);
    }
}
