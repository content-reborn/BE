package org.vnptai.contentreborn.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "social_post", indexes = {
    @Index(name = "idx_doc_id", columnList = "doc_id"),
    @Index(name = "idx_data_source", columnList = "data_source"),
    @Index(name = "idx_doc_type", columnList = "doc_type"),
    @Index(name = "idx_senti", columnList = "senti"),
    @Index(name = "idx_create_date", columnList = "create_date"),
    @Index(name = "idx_domain", columnList = "domain")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==== ID & SOURCE ====
    @Column(name = "doc_id", unique = true)
    private String docId;

    @Column(name = "source_id")
    private String sourceId;

    @Column(name = "source_name")
    private String sourceName;

    private String domain;

    @Column(name = "data_source")
    private String dataSource; // media / np / news

    @Column(name = "doc_type")
    private String docType; // user_post / news / comment

    // ==== USER / AUTHOR ====
    @Column(name = "user_id")
    private String userId;

    @Column(name = "user_name")
    private String userName;

    // ==== CONTENT ====
    @Column(columnDefinition = "TEXT")
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(name = "post_link", columnDefinition = "TEXT")
    private String postLink;

    // ==== MEDIA ====
    private String type; // status / photo / video

    @Column(columnDefinition = "TEXT")
    private String pictures; // JSON array as string

    @Column(name = "logo_link", columnDefinition = "TEXT")
    private String logoLink; // JSON array as string

    // ==== LOCATION ====
    @Column(columnDefinition = "TEXT")
    private String provinces; // JSON array as string

    // ==== TAGS ====
    @Column(columnDefinition = "TEXT")
    private String categories; // JSON array as string

    @Column(columnDefinition = "TEXT")
    private String keywords; // JSON array as string

    @Column(columnDefinition = "TEXT")
    private String hashtags; // JSON array as string

    // ==== SENTIMENT ====
    private String senti; // positive / neutral / negative

    @Column(name = "senti_ratio", columnDefinition = "TEXT")
    private String sentiRatio; // JSON object as string

    // ==== METRICS ====
    @Column(name = "num_likes")
    private Integer numLikes;

    @Column(name = "num_comments")
    private Integer numComments;

    @Column(name = "num_shares")
    private Integer numShares;

    @Column(name = "num_views")
    private Integer numViews;

    @Column(name = "num_interactions")
    private Integer numInteractions;

    @Column(columnDefinition = "TEXT")
    private String reactions; // JSON object as string

    // ==== FLAGS ====
    @Column(name = "is_kol")
    private Boolean isKol;

    @Column(name = "is_spam")
    private Boolean isSpam;

    // ==== TIME ====
    @Column(name = "create_date")
    private LocalDateTime createDate;

    @Column(name = "collect_date")
    private LocalDateTime collectDate;

    // ==== AUDIT ====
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
