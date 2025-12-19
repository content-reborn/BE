package org.vnptai.contentreborn.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenerateDraftRequestDTO {
    private String formatType;
    private PackControlsDTO controls;
}

