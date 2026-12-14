
package com.byventure.byventure_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "archived")
public class Archived {

    @EmbeddedId
    private ArchivedId id;

    @Column(name = "archived_at", nullable = false)
    private OffsetDateTime archivedAt;

    protected Archived() {
    }

    public Archived(ArchivedId id, OffsetDateTime archivedAt) {
        this.id = id;
        this.archivedAt = archivedAt;
    }

    public ArchivedId getId() {
        return id;
    }

    public OffsetDateTime getArchivedAt() {
        return archivedAt;
    }
}
