package org.vnptai.contentreborn.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsDTO {
    private Long totalContent;
    private Long drafts;
    private Long approved;
}

