package org.vnptai.contentreborn.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExportPackDTO {
    private LocalDateTime exportedAt;
    private String mvpVersion;
    private RebornPackDTO pack;
    private ContentItemDTO content;
}

