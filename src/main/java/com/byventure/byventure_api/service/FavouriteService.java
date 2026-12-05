package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.response.FavouriteResponse;
import com.byventure.byventure_api.mapper.FavouriteMapper;
import com.byventure.byventure_api.repository.FavouriteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class FavouriteService {

    private final FavouriteRepository favouriteRepository;
    private final FavouriteMapper favouriteMapper;

    public FavouriteService(
            FavouriteRepository favouriteRepository,
            FavouriteMapper favouriteMapper) {
        this.favouriteRepository = favouriteRepository;
        this.favouriteMapper = favouriteMapper;
    }

    @Transactional(readOnly = true)
    public List<FavouriteResponse> getUserFavourites(UUID userId) {
        return favouriteRepository.findAllByUserId(userId)
                .stream()
                .map(favouriteMapper::toResponse)
                .toList();
    }
}
