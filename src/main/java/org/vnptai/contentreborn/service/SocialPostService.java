package org.vnptai.contentreborn.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vnptai.contentreborn.dto.*;
import org.vnptai.contentreborn.entity.SocialPost;
import org.vnptai.contentreborn.repository.SocialPostRepository;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SocialPostService {

    private final SocialPostRepository repository;
    private final ObjectMapper objectMapper;

    // ==================== API 1: LẤY DANH SÁCH POSTS ====================

    @Transactional(readOnly = true)
    public PageResponse<SocialPostResponse> getPosts(
            String searchText,
            String dataSource,
            String docType,
            String domain,
            String senti,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<SocialPost> pageResult = repository.searchPosts(
                searchText,
                dataSource,
                docType,
                domain,
                senti,
                fromDate,
                toDate,
                pageable
        );

        List<SocialPostResponse> content = pageResult.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return PageResponse.<SocialPostResponse>builder()
                .content(content)
                .page(pageResult.getNumber())
                .size(pageResult.getSize())
                .totalElements(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .first(pageResult.isFirst())
                .last(pageResult.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public SocialPostResponse getByDocId(String docId) {
        return repository.findByDocId(docId)
                .map(this::toResponse)
                .orElse(null);
    }

    // ==================== API 2: IMPORT DỮ LIỆU TỪ FILE ====================

    @Transactional
    public ImportResponse importData(String projectId, String category, ImportRequest request) {
        if (request == null || request.getData() == null || request.getData().isEmpty()) {
            return ImportResponse.builder()
                    .success(false)
                    .message("Không có dữ liệu để import")
                    .totalRecords(0)
                    .importedCount(0)
                    .skippedCount(0)
                    .skippedDocIds(new ArrayList<>())
                    .build();
        }

        List<ImportRequest.DataItem> dataItems = request.getData();
        int totalRecords = dataItems.size();

        // Lấy tất cả docId đã tồn tại
        List<String> incomingDocIds = dataItems.stream()
                .filter(item -> item.getSource() != null && item.getSource().getDocId() != null)
                .map(item -> item.getSource().getDocId())
                .collect(Collectors.toList());

        Set<String> existingDocIds = repository.findAllByDocIdIn(incomingDocIds).stream()
                .map(SocialPost::getDocId)
                .collect(Collectors.toSet());

        List<SocialPost> postsToSave = new ArrayList<>();
        List<String> skippedDocIds = new ArrayList<>();

        for (ImportRequest.DataItem item : dataItems) {
            if (item.getSource() == null) {
                continue;
            }

            ImportRequest.SourceData source = item.getSource();
            String docId = source.getDocId();

            // Skip nếu đã tồn tại
            if (docId != null && existingDocIds.contains(docId)) {
                skippedDocIds.add(docId);
                continue;
            }

            SocialPost post = mapToEntity(projectId, category, source);
            postsToSave.add(post);
        }

        // Batch save
        if (!postsToSave.isEmpty()) {
            repository.saveAll(postsToSave);
        }

        log.info("Import completed: total={}, imported={}, skipped={}",
                totalRecords, postsToSave.size(), skippedDocIds.size());

        return ImportResponse.builder()
                .success(true)
                .message("Import thành công")
                .totalRecords(totalRecords)
                .importedCount(postsToSave.size())
                .skippedCount(skippedDocIds.size())
                .skippedDocIds(skippedDocIds.size() > 100 
                        ? skippedDocIds.subList(0, 100) 
                        : skippedDocIds)
                .build();
    }

    // ==================== FILTER OPTIONS ====================

    @Transactional(readOnly = true)
    public List<String> getDataSources() {
        return repository.findDistinctDataSources();
    }

    @Transactional(readOnly = true)
    public List<String> getDocTypes() {
        return repository.findDistinctDocTypes();
    }

    @Transactional(readOnly = true)
    public List<String> getDomains() {
        return repository.findDistinctDomains();
    }

    @Transactional(readOnly = true)
    public List<String> getSentiments() {
        return repository.findDistinctSentiments();
    }

    // ==================== PRIVATE HELPER METHODS ====================

    private SocialPost mapToEntity(String projectId, String category, ImportRequest.SourceData source) {
        List<String> provinces = source.getProvinces() != null ? source.getProvinces() : source.getProvincesV1();
        
        return SocialPost.builder()
                .projectId(projectId)
                .category(category)
                .docId(source.getDocId())
                .sourceId(source.getSourceId())
                .sourceName(source.getSourceName())
                .domain(source.getDomain())
                .dataSource(source.getDataSource())
                .docType(source.getDocType())
                .userId(source.getUserId())
                .userName(source.getUserName())
                .title(source.getTitle())
                .content(source.getContent())
                .description(source.getDescription())
                .summary(source.getSummary())
                .postLink(source.getPostLink())
                .type(source.getType())
                .pictures(toJson(source.getPictures()))
                .logoLink(toJson(source.getLogoLink()))
                .provinces(toJson(provinces))
                .categories(toJson(source.getCategories()))
                .keywords(toJson(source.getKeywords()))
                .hashtags(toJson(source.getHashtags()))
                .senti(source.getSenti())
                .sentiRatio(toJson(source.getSentiRatio()))
                .numLikes(source.getNumLikes())
                .numComments(source.getNumComments())
                .numShares(source.getNumShares())
                .numViews(source.getNumViews())
                .numInteractions(source.getNumInteractions())
                .reactions(toJson(source.getReactions()))
                .isKol(source.getIsKol())
                .isSpam(source.getIsSpam())
                .createDate(parseDateTime(source.getCreateDate()))
                .collectDate(parseDateTime(source.getCollectDate()))
                .build();
    }

    private LocalDateTime parseDateTime(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        try {
            OffsetDateTime odt = OffsetDateTime.parse(dateStr, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            return odt.toLocalDateTime();
        } catch (DateTimeParseException e) {
            try {
                return LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            } catch (DateTimeParseException e2) {
                log.warn("Cannot parse date: {}", dateStr);
                return null;
            }
        }
    }

    private String toJson(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.warn("Cannot serialize to JSON: {}", e.getMessage());
            return null;
        }
    }

    private List<String> fromJsonList(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            log.warn("Cannot parse JSON list: {}", e.getMessage());
            return null;
        }
    }

    private Map<String, Double> fromJsonMapDouble(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Double>>() {});
        } catch (JsonProcessingException e) {
            log.warn("Cannot parse JSON map: {}", e.getMessage());
            return null;
        }
    }

    private Map<String, Integer> fromJsonMapInt(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Integer>>() {});
        } catch (JsonProcessingException e) {
            log.warn("Cannot parse JSON map: {}", e.getMessage());
            return null;
        }
    }

    private SocialPostResponse toResponse(SocialPost entity) {
        return SocialPostResponse.builder()
                .id(entity.getId())
                .projectId(entity.getProjectId())
                .category(entity.getCategory())
                .docId(entity.getDocId())
                .sourceId(entity.getSourceId())
                .sourceName(entity.getSourceName())
                .domain(entity.getDomain())
                .dataSource(entity.getDataSource())
                .docType(entity.getDocType())
                .userId(entity.getUserId())
                .userName(entity.getUserName())
                .title(entity.getTitle())
                .content(entity.getContent())
                .description(entity.getDescription())
                .summary(entity.getSummary())
                .postLink(entity.getPostLink())
                .type(entity.getType())
                .pictures(fromJsonList(entity.getPictures()))
                .logoLink(fromJsonList(entity.getLogoLink()))
                .provinces(fromJsonList(entity.getProvinces()))
                .categories(fromJsonList(entity.getCategories()))
                .keywords(fromJsonList(entity.getKeywords()))
                .hashtags(fromJsonList(entity.getHashtags()))
                .senti(entity.getSenti())
                .sentiRatio(fromJsonMapDouble(entity.getSentiRatio()))
                .numLikes(entity.getNumLikes())
                .numComments(entity.getNumComments())
                .numShares(entity.getNumShares())
                .numViews(entity.getNumViews())
                .numInteractions(entity.getNumInteractions())
                .reactions(fromJsonMapInt(entity.getReactions()))
                .isKol(entity.getIsKol())
                .isSpam(entity.getIsSpam())
                .createDate(entity.getCreateDate())
                .collectDate(entity.getCollectDate())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}


