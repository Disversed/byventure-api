package com.byventure.byventure_api.mapper;

import com.byventure.byventure_api.dto.response.PublicationResponse;
import com.byventure.byventure_api.entity.Publication;
import org.springframework.stereotype.Component;

@Component
public class PublicationMapper {

    public PublicationResponse toResponse(Publication publication) {
        return new PublicationResponse(
                publication.getId(),
                publication.getUserId(),
                publication.getTravelId(),
                publication.getTitle(),
                publication.getDescription(),
                publication.getCoverPhotoUrl(),
                publication.getPhotos(),
                publication.getPublishedAt()
        );
    }
}
