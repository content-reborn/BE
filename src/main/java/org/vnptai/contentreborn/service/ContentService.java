package org.vnptai.contentreborn.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vnptai.contentreborn.dto.ContentFilterDTO;
import org.vnptai.contentreborn.dto.ContentItemDTO;
import org.vnptai.contentreborn.entity.ContentItem;
import org.vnptai.contentreborn.mapper.ContentMapper;
import org.vnptai.contentreborn.repository.ContentItemRepository;
import org.vnptai.contentreborn.specification.ContentSpecifications;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContentService {

    private final ContentItemRepository contentRepository;
    private final ContentMapper contentMapper;

    public List<ContentItemDTO> listContents(ContentFilterDTO filter) {
        Sort sort = Sort.by(Sort.Direction.DESC, "resurfaceScore");
        List<ContentItem> contents = contentRepository.findAll(
                ContentSpecifications.withFilters(filter), sort
        );
        return contentMapper.entitiesToDTOs(contents);
    }

    public Optional<ContentItemDTO> getContent(String id) {
        return contentRepository.findById(id)
                .map(contentMapper::entityToDTO);
    }

    public List<ContentItemDTO> getTopContents(int limit) {
        return contentMapper.entitiesToDTOs(
                contentRepository.findTop5ByOrderByResurfaceScoreDesc()
        );
    }

    public List<String> getAllCategories() {
        return contentRepository.findDistinctCategories();
    }

    public long getTotalCount() {
        return contentRepository.count();
    }

    @Transactional
    public ContentItemDTO saveContent(ContentItem content) {
        ContentItem saved = contentRepository.save(content);
        return contentMapper.entityToDTO(saved);
    }
}

