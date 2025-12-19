package org.vnptai.contentreborn.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PackAssetsDTO {
    private List<String> urls;
}

