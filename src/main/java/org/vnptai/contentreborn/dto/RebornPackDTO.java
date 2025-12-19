package org.vnptai.contentreborn.dto;

import com.googlecode.jmapper.annotations.JMap;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RebornPackDTO {

    @JMap
    private String id;

    @JMap
    private String contentId;

    private String status;

    private String formatType;

    @JMap
    private String assignee;

    @JMap
    private LocalDateTime dueDate;

    private PackControlsDTO controls;

    @JMap
    private String draftText;

    private List<PackVersionDTO> versions;

    private PackChecklistDTO checklist;

    private PackAssetsDTO assets;

    @JMap
    private LocalDateTime updatedAt;
}

