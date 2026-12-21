package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.request.CreatePublicationRequest;
import com.byventure.byventure_api.dto.response.PageResponse;
import com.byventure.byventure_api.dto.response.PublicationResponse;
import com.byventure.byventure_api.entity.Publication;
import com.byventure.byventure_api.exception.ApiException;
import com.byventure.byventure_api.mapper.PublicationMapper;
import com.byventure.byventure_api.repository.FavouriteRepository;
import com.byventure.byventure_api.repository.PublicationRepository;
import com.byventure.byventure_api.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class PublicationService {

    private final PublicationRepository publicationRepository;
    private final FavouriteRepository favouriteRepository;
    private final PublicationMapper publicationMapper;
    private final UserRepository userRepository;
    private final TravelAccessService travelAccessService;

    public PublicationService(
            PublicationRepository publicationRepository,
            FavouriteRepository favouriteRepository,
            PublicationMapper publicationMapper,
            UserRepository userRepository,
            TravelAccessService travelAccessService) {
        this.publicationRepository = publicationRepository;
        this.favouriteRepository = favouriteRepository;
        this.publicationMapper = publicationMapper;
        this.userRepository = userRepository;
        this.travelAccessService = travelAccessService;
    }

    @Transactional
    public PublicationResponse createPublication(Long userId, CreatePublicationRequest request) {
        travelAccessService.requireOwnedTravel(request.travelId(), userId);

        Publication publication = new Publication();

        publication.setUserId(userId);
        publication.setTravelId(request.travelId());
        publication.setTitle(request.title());
        publication.setDescription(request.description());
        publication.setCoverPhotoUrl(request.coverPhotoUrl());
        publication.setPhotos(request.photos());
        publication.setPublishedAt(OffsetDateTime.now());

        Publication saved = publicationRepository.save(publication);

        return publicationMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PublicationResponse getPublication(Long publicationId) {
        return publicationRepository.findById(publicationId)
                .map(publicationMapper::toResponse)
                .orElseThrow(() -> ApiException.notFound(
                        "PUBLICATION_NOT_FOUND",
                        "Публикация не найдена"
                ));
    }

    @Transactional(readOnly = true)
    public PageResponse<PublicationResponse> getFeed(int page, int size, Long excludeUserId) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Order.desc("publishedAt"), Sort.Order.desc("id"))
        );

        Page<PublicationResponse> result = publicationRepository
                .findAllByUserIdNot(excludeUserId, pageable)
                .map(publicationMapper::toResponse);

        return PageResponse.of(result);
    }

    @Transactional(readOnly = true)
    public List<PublicationResponse> getUserPublications(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw ApiException.notFound("USER_NOT_FOUND", "Пользователь не найден");
        }

        return publicationRepository
                .findAllByUserIdOrderByPublishedAtDesc(userId)
                .stream()
                .map(publicationMapper::toResponse)
                .toList();
    }

    @Transactional
    public void deletePublication(Long userId, Long publicationId) {
        Publication publication = publicationRepository.findById(publicationId)
                .orElseThrow(() -> ApiException.notFound(
                        "PUBLICATION_NOT_FOUND",
                        "Публикация не найдена"
                ));

        if (!Objects.equals(publication.getUserId(), userId)) {
            throw ApiException.forbidden("Нет доступа к удалению чужой публикации");
        }

        // Удаляем только запись публикации и ссылки избранного на неё.
        // Travel, Archived, события, билеты и бюджет не затрагиваются.
        favouriteRepository.deleteAllByPublicationId(publicationId);
        publicationRepository.delete(publication);
    }
}
