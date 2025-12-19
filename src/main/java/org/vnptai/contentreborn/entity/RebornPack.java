package org.vnptai.contentreborn.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "reborn_packs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RebornPack {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "content_id", nullable = false)
    private String contentId;

    @Enumerated(EnumType.STRING)
    private PackStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "format_type")
    private FormatType formatType;

    private String assignee;

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    // Controls
    @Enumerated(EnumType.STRING)
    private ToneType tone;

    private String audience;
    private String cta;

    @Column(name = "draft_text", columnDefinition = "TEXT")
    private String draftText;

    @OneToMany(mappedBy = "pack", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<PackVersion> versions = new ArrayList<>();

    // Checklist
    @Column(name = "fact_check")
    @Builder.Default
    private Boolean factCheck = false;

    @Builder.Default
    private Boolean rights = false;

    @Builder.Default
    private Boolean sensitive = false;

    @Column(name = "editor_final")
    @Builder.Default
    private Boolean editorFinal = false;

    // Assets
    @ElementCollection
    @CollectionTable(name = "pack_assets", joinColumns = @JoinColumn(name = "pack_id"))
    @Column(name = "asset_url")
    @Builder.Default
    private List<String> assetUrls = new ArrayList<>();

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

