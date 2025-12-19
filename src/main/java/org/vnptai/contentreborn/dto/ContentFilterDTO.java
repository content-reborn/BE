package org.vnptai.contentreborn.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentFilterDTO {
    private String searchText;
    private String category;
    private Integer minScore;
    private Integer maxScore;
    private String risk;
}

