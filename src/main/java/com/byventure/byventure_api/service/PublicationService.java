
package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.request.CreatePublicationRequest;
import com.byventure.byventure_api.dto.response.PublicationResponse;
import com.byventure.byventure_api.entity.Publication;
import com.byventure.byventure_api.mapper.PublicationMapper;
import com.byventure.byventure_api.repository.PublicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class PublicationService {

    private final PublicationRepository publicationRepository;
    private final PublicationMapper publicationMapper;

    public PublicationService(
            PublicationRepository publicationRepository,
            PublicationMapper publicationMapper) {
        this.publicationRepository = publicationRepository;
        this.publicationMapper = publicationMapper;
    }

    @Transactional
    public PublicationResponse createPublication(CreatePublicationRequest request) {
        Publication publication = new Publication();

        publication.setUserId(request.userId());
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
    public List<PublicationResponse> getUserPublications(Long userId) {
        return publicationRepository
                .findAllByUserIdOrderByPublishedAtDesc(userId)
                .stream()
                .map(publicationMapper::toResponse)
                .toList();
    }
}
