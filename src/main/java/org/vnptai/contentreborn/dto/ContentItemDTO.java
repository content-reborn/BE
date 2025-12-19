package org.vnptai.contentreborn.dto;

import com.googlecode.jmapper.annotations.JMap;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentItemDTO {

    @JMap
    private String id;

    @JMap
    private String title;

    @JMap
    private String category;

    @JMap
    private LocalDateTime publishedAt;

    @JMap
    private String excerpt;

    @JMap
    private String url;

    @JMap
    private Integer resurfaceScore;

    @JMap
    private List<String> reasons;

    private List<String> risks;

    private ContentMetricsDTO metrics;

    // Score breakdown for BreakdownPanel
    @JMap
    private Integer evergreenScore;

    @JMap
    private Integer trendScore;
}

