
package com.byventure.byventure_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ArchivedId implements Serializable {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "travel_id", nullable = false)
    private Long travelId;

    protected ArchivedId() {
    }

    public ArchivedId(Long userId, Long travelId) {
        this.userId = userId;
        this.travelId = travelId;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getTravelId() {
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
