package org.vnptai.contentreborn.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PackChecklistDTO {
    private Boolean factCheck;
    private Boolean rights;
    private Boolean sensitive;
    private Boolean editorFinal;
}

