package org.vnptai.contentreborn.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * DTO để parse file JSON import với cấu trúc:
 * {
 *   "success": true,
 *   "data": [
 *     {
 *       "_index": "...",
 *       "_id": "...",
 *       "_source": { ... dữ liệu thực ... }
 *     }
 *   ]
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ImportRequest {

    private boolean success;
    private List<DataItem> data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DataItem {
        
        @JsonProperty("_index")
        private String index;
        
        @JsonProperty("_id")
        private String id;
        
        @JsonProperty("_source")
        private SourceData source;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SourceData {
        
        private String docId;
        private String sourceId;
        private String sourceName;
        private String domain;
        private String dataSource;
        private String docType;
        
        private String userId;
        private String userName;
        
        private String title;
        private String content;
        private String description;
        private String summary;
        private String postLink;
        
        private String type;
        private List<String> pictures;
        private List<String> logoLink;
        
        private List<String> provinces;
        @JsonProperty("provinces_v1")
        private List<String> provincesV1;
        
        private List<String> categories;
        private List<String> keywords;
        private List<String> hashtags;
        
        private String senti;
        private Map<String, Double> sentiRatio;
        
        private Integer numLikes;
        private Integer numComments;
        private Integer numShares;
        private Integer numViews;
        private Integer numInteractions;
        private Map<String, Integer> reactions;
        
        private Boolean isKol;
        private Boolean isSpam;
        
        private String createDate;
        private String collectDate;
    }
}



