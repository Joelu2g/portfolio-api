package com.joelsongho.portfolio_api.profile.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "profile")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "title_fr", nullable = false, length = 255)
    private String titleFr;

    @Column(name = "title_en", nullable = false, length = 255)
    private String titleEn;

    @Column(name = "bio_fr", columnDefinition = "TEXT")
    private String bioFr;

    @Column(name = "bio_en", columnDefinition = "TEXT")
    private String bioEn;

    @Column(name = "location", length = 150)
    private String location;

    @Column(name = "availability_status", length = 100)
    private String availabilityStatus;

    @Column(name = "hero_image_url", length = 500)
    private String heroImageUrl;

    @Column(name = "cv_url_fr", length = 500)
    private String cvUrlFr;

    @Column(name = "cv_url_en", length = 500)
    private String cvUrlEn;

    @Column(name = "email_public", nullable = false, length = 150)
    private String emailPublic;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.updatedAt = LocalDateTime.now(ZoneOffset.UTC);
    }
}
