package org.vnptai.contentreborn.dto;

import com.googlecode.jmapper.annotations.JMap;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PackVersionDTO {

    @JMap
    private String id;

    @JMap
    private LocalDateTime createdAt;

    @JMap
    private String text;

    @JMap
    private String note;
}

