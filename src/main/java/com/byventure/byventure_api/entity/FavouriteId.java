package com.byventure.byventure_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class FavouriteId implements Serializable {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "publication_id", nullable = false)
    private UUID publicationId;

    protected FavouriteId() {
    }

    public FavouriteId(UUID userId, UUID publicationId) {
        this.userId = userId;
        this.publicationId = publicationId;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getPublicationId() {
        return publicationId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FavouriteId that)) return false;
        return Objects.equals(userId, that.userId)
                && Objects.equals(publicationId, that.publicationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, publicationId);
    }
}
