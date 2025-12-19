package org.vnptai.contentreborn.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "content_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String title;

    private String category;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(columnDefinition = "TEXT")
    private String excerpt;

    private String url;

    @Column(name = "resurface_score")
    private Integer resurfaceScore;

    // Score breakdown
    @Column(name = "evergreen_score")
    private Integer evergreenScore;

    @Column(name = "trend_score")
    private Integer trendScore;

    @ElementCollection
    @CollectionTable(name = "content_reasons", joinColumns = @JoinColumn(name = "content_id"))
    @Column(name = "reason")
    @Builder.Default
    private List<String> reasons = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "content_risks", joinColumns = @JoinColumn(name = "content_id"))
    @Column(name = "risk")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private List<RiskType> risks = new ArrayList<>();

    // Metrics
    private Long views;
    private Double ctr;

    @Column(name = "avg_read_time_sec")
    private Integer avgReadTimeSec;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

