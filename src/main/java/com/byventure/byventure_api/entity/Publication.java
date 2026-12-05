package com.byventure.byventure_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "publications")
public class Publication {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "travel_id", nullable = false)
    private UUID travelId;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "description")
    private String description;

    @Column(name = "cover_photo_url")
    private String coverPhotoUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "photos", columnDefinition = "jsonb")
    private List<String> photos;

    @Column(name = "published_at", nullable = false)
    private OffsetDateTime publishedAt;

    protected Publication() {
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getTravelId() {
        return travelId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCoverPhotoUrl() {
        return coverPhotoUrl;
    }

    public List<String> getPhotos() {
        return photos;
    }

    public OffsetDateTime getPublishedAt() {
        return publishedAt;
    }
}
