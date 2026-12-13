
package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.request.CreateFavouriteRequest;
import com.byventure.byventure_api.dto.response.FavouriteResponse;
import com.byventure.byventure_api.service.FavouriteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/favourites")
public class FavouriteController {

    private final FavouriteService favouriteService;

    public FavouriteController(FavouriteService favouriteService) {
        this.favouriteService = favouriteService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FavouriteResponse createFavourite(
            @Valid @RequestBody CreateFavouriteRequest request) {
        return favouriteService.createFavourite(request);
    }

    @GetMapping("/user/{userId}")
    public List<FavouriteResponse> getUserFavourites(
            @PathVariable Long userId) {
        return favouriteService.getUserFavourites(userId);
    }
}
