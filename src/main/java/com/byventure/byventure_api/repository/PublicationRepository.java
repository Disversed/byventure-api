package com.byventure.byventure_api.repository;

import com.byventure.byventure_api.entity.Publication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PublicationRepository
        extends JpaRepository<Publication, UUID> {

    List<Publication> findAllByUserIdOrderByPublishedAtDesc(UUID userId);
}
