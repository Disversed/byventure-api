package com.byventure.byventure_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class ArchivedId implements Serializable {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "travel_id", nullable = false)
    private UUID travelId;

    protected ArchivedId() {
    }

    public ArchivedId(UUID userId, UUID travelId) {
        this.userId = userId;
        this.travelId = travelId;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getTravelId() {
        return travelId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ArchivedId that)) return false;
        return Objects.equals(userId, that.userId)
                && Objects.equals(travelId, that.travelId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, travelId);
    }
}
