package org.vnptai.contentreborn.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentMetricsDTO {
    private Long views;
    private Double ctr;
    private Integer avgReadTimeSec;
}

