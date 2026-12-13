
package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.request.CreateFavouriteRequest;
import com.byventure.byventure_api.dto.response.FavouriteResponse;
import com.byventure.byventure_api.entity.Favourite;
import com.byventure.byventure_api.entity.FavouriteId;
import com.byventure.byventure_api.mapper.FavouriteMapper;
import com.byventure.byventure_api.repository.FavouriteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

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

    @Transactional
    public FavouriteResponse createFavourite(CreateFavouriteRequest request) {
        FavouriteId id = new FavouriteId(
                request.userId(),
                request.publicationId()
        );

        Favourite favourite = new Favourite(id, OffsetDateTime.now());

        Favourite saved = favouriteRepository.save(favourite);

        return favouriteMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FavouriteResponse> getUserFavourites(Long userId) {
        return favouriteRepository.findAllByUserId(userId)
                .stream()
                .map(favouriteMapper::toResponse)
                .toList();
    }
}
