package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.request.CreateFavouriteRequest;
import com.byventure.byventure_api.dto.response.FavouriteResponse;
import com.byventure.byventure_api.entity.Favourite;
import com.byventure.byventure_api.entity.FavouriteId;
import com.byventure.byventure_api.exception.ApiException;
import com.byventure.byventure_api.mapper.FavouriteMapper;
import com.byventure.byventure_api.repository.FavouriteRepository;
import com.byventure.byventure_api.repository.PublicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class FavouriteService {

    private final FavouriteRepository favouriteRepository;
    private final FavouriteMapper favouriteMapper;
    private final PublicationRepository publicationRepository;

    public FavouriteService(
            FavouriteRepository favouriteRepository,
            FavouriteMapper favouriteMapper,
            PublicationRepository publicationRepository) {
        this.favouriteRepository = favouriteRepository;
        this.favouriteMapper = favouriteMapper;
        this.publicationRepository = publicationRepository;
    }

    @Transactional
    public FavouriteResponse createFavourite(Long userId, CreateFavouriteRequest request) {
        if (!publicationRepository.existsById(request.publicationId())) {
            throw ApiException.notFound("PUBLICATION_NOT_FOUND", "Публикация не найдена");
        }

        FavouriteId id = new FavouriteId(userId, request.publicationId());
        if (favouriteRepository.existsById(id)) {
            throw ApiException.conflict(
                    "PUBLICATION_ALREADY_FAVOURITE",
                    "Публикация уже добавлена в избранное"
            );
        }

        Favourite favourite = new Favourite(id, OffsetDateTime.now());
        Favourite saved = favouriteRepository.save(favourite);

        return favouriteMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FavouriteResponse> getUserFavourites(Long currentUserId, Long requestedUserId) {
        requireSameUser(currentUserId, requestedUserId);

        return favouriteRepository.findAllByUserId(currentUserId)
                .stream()
                .map(favouriteMapper::toResponse)
                .toList();
    }

    @Transactional
    public void deleteFavourite(Long userId, Long publicationId) {
        Favourite favourite = favouriteRepository
                .findById(new FavouriteId(userId, publicationId))
                .orElseThrow(() -> ApiException.notFound(
                        "FAVOURITE_NOT_FOUND",
                        "Публикация не найдена в избранном"
                ));

        favouriteRepository.delete(favourite);
    }

    private void requireSameUser(Long currentUserId, Long requestedUserId) {
        if (!Objects.equals(currentUserId, requestedUserId)) {
            throw ApiException.forbidden("Нет доступа к избранному другого пользователя");
        }
    }
}
