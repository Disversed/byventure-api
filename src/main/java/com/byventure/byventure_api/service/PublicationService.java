package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.response.PublicationResponse;
import com.byventure.byventure_api.mapper.PublicationMapper;
import com.byventure.byventure_api.repository.PublicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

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

    @Transactional(readOnly = true)
    public List<PublicationResponse> getUserPublications(UUID userId) {
        return publicationRepository
                .findAllByUserIdOrderByPublishedAtDesc(userId)
                .stream()
                .map(publicationMapper::toResponse)
                .toList();
    }
}
