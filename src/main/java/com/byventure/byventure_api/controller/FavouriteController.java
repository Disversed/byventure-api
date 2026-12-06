
package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.response.FavouriteResponse;
import com.byventure.byventure_api.service.FavouriteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/favourites")
public class FavouriteController {

    private final FavouriteService favouriteService;

    public FavouriteController(FavouriteService favouriteService) {
        this.favouriteService = favouriteService;
    }

    @GetMapping("/user/{userId}")
    public List<FavouriteResponse> getUserFavourites(
            @PathVariable UUID userId) {
        return favouriteService.getUserFavourites(userId);
    }
}
