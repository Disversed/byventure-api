
package com.byventure.byventure_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "favourites")
public class Favourite {

    @EmbeddedId
    private FavouriteId id;

    @Column(name = "added_at", nullable = false)
    private OffsetDateTime addedAt;

    protected Favourite() {
    }

    public Favourite(FavouriteId id, OffsetDateTime addedAt) {
        this.id = id;
        this.addedAt = addedAt;
    }

    public FavouriteId getId() {
        return id;
    }

    public OffsetDateTime getAddedAt() {
        return addedAt;
    }
}
