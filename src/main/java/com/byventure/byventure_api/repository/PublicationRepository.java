
package com.byventure.byventure_api.repository;

import com.byventure.byventure_api.entity.Publication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PublicationRepository
        extends JpaRepository<Publication, Long> {

    List<Publication> findAllByUserIdOrderByPublishedAtDesc(Long userId);

    Page<Publication> findAllByUserIdNot(Long userId, Pageable pageable);

    boolean existsByTravelId(Long travelId);
}
