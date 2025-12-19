package org.vnptai.contentreborn.mapper;

import com.googlecode.jmapper.JMapper;
import org.springframework.stereotype.Component;
import org.vnptai.contentreborn.dto.ContentItemDTO;
import org.vnptai.contentreborn.dto.ContentMetricsDTO;
import org.vnptai.contentreborn.entity.ContentItem;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ContentMapper {

    private final JMapper<ContentItemDTO, ContentItem> toDTO;
    private final JMapper<ContentItem, ContentItemDTO> toEntity;

    public ContentMapper() {
        this.toDTO = new JMapper<>(ContentItemDTO.class, ContentItem.class);
        this.toEntity = new JMapper<>(ContentItem.class, ContentItemDTO.class);
    }

    public ContentItemDTO entityToDTO(ContentItem entity) {
        if (entity == null) return null;

        ContentItemDTO dto = toDTO.getDestination(entity);

        // Map risks as strings
        if (entity.getRisks() != null) {
            dto.setRisks(entity.getRisks().stream()
                    .map(Enum::name)
                    .collect(Collectors.toList()));
        }

        // Map metrics
        dto.setMetrics(ContentMetricsDTO.builder()
                .views(entity.getViews())
                .ctr(entity.getCtr())
                .avgReadTimeSec(entity.getAvgReadTimeSec())
                .build());

        return dto;
    }

    public ContentItem dtoToEntity(ContentItemDTO dto) {
        if (dto == null) return null;
        return toEntity.getDestination(dto);
    }

    public List<ContentItemDTO> entitiesToDTOs(List<ContentItem> entities) {
        return entities.stream()
                .map(this::entityToDTO)
                .collect(Collectors.toList());
    }
}

