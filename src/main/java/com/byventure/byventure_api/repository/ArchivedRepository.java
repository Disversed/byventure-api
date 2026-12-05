package com.byventure.byventure_api.repository;

import com.byventure.byventure_api.entity.Archived;
import com.byventure.byventure_api.entity.ArchivedId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ArchivedRepository
        extends JpaRepository<Archived, ArchivedId> {

    @Query("""
            SELECT a
            FROM Archived a
            WHERE a.id.userId = :userId
            ORDER BY a.archivedAt DESC
            """)
    List<Archived> findAllByUserId(@Param("userId") UUID userId);
}
