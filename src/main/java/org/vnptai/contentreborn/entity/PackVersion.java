package org.vnptai.contentreborn.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "pack_versions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PackVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pack_id", nullable = false)
    @ToString.Exclude
    private RebornPack pack;

    @Column(columnDefinition = "TEXT")
    private String text;

    private String note;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

