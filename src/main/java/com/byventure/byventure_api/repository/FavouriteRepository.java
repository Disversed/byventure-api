package com.byventure.byventure_api.repository;

import com.byventure.byventure_api.entity.Favourite;
import com.byventure.byventure_api.entity.FavouriteId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface FavouriteRepository
        extends JpaRepository<Favourite, FavouriteId> {

    @Query("""
            SELECT f
            FROM Favourite f
            WHERE f.id.userId = :userId
            ORDER BY f.addedAt DESC
            """)
    List<Favourite> findAllByUserId(@Param("userId") UUID userId);
}
