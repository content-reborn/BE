package org.vnptai.contentreborn.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImportResponse {

    private boolean success;
    private String message;
    private int totalRecords;
    private int importedCount;
    private int skippedCount;
    private List<String> skippedDocIds;
}



