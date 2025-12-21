package org.vnptai.contentreborn.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialPostResponse {

    private Long id;
    private String projectId;
    private String category;
    private String docId;
    
    // Source
    private String sourceId;
    private String sourceName;
    private String domain;
    private String dataSource;
    private String docType;
    
    // User
    private String userId;
    private String userName;
    
    // Content
    private String title;
    private String content;
    private String description;
    private String summary;
    private String postLink;
    
    // Media
    private String type;
    private List<String> pictures;
    private List<String> logoLink;
    
    // Location & Tags
    private List<String> provinces;
    private List<String> categories;
    private List<String> keywords;
    private List<String> hashtags;
    
    // Sentiment
    private String senti;
    private Map<String, Double> sentiRatio;
    
    // Metrics
    private Integer numLikes;
    private Integer numComments;
    private Integer numShares;
    private Integer numViews;
    private Integer numInteractions;
    private Map<String, Integer> reactions;
    
    // Flags
    private Boolean isKol;
    private Boolean isSpam;
    
    // Time
    private LocalDateTime createDate;
    private LocalDateTime collectDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


