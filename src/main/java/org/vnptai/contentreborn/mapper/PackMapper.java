package org.vnptai.contentreborn.mapper;

import com.googlecode.jmapper.JMapper;
import org.springframework.stereotype.Component;
import org.vnptai.contentreborn.dto.*;
import org.vnptai.contentreborn.entity.*;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PackMapper {

    private final JMapper<RebornPackDTO, RebornPack> toDTOMapper;
    private final JMapper<PackVersionDTO, PackVersion> versionToDTOMapper;

    public PackMapper() {
        this.toDTOMapper = new JMapper<>(RebornPackDTO.class, RebornPack.class);
        this.versionToDTOMapper = new JMapper<>(PackVersionDTO.class, PackVersion.class);
    }

    public RebornPackDTO entityToDTO(RebornPack entity) {
        if (entity == null) return null;

        RebornPackDTO dto = toDTOMapper.getDestination(entity);

        // Map status and formatType as strings
        dto.setStatus(entity.getStatus() != null ? entity.getStatus().name() : null);
        dto.setFormatType(entity.getFormatType() != null ? entity.getFormatType().name() : null);

        // Map controls
        dto.setControls(PackControlsDTO.builder()
                .tone(entity.getTone() != null ? entity.getTone().name() : null)
                .audience(entity.getAudience())
                .cta(entity.getCta())
                .build());

        // Map checklist
        dto.setChecklist(PackChecklistDTO.builder()
                .factCheck(entity.getFactCheck())
                .rights(entity.getRights())
                .sensitive(entity.getSensitive())
                .editorFinal(entity.getEditorFinal())
                .build());

        // Map assets
        dto.setAssets(PackAssetsDTO.builder()
                .urls(entity.getAssetUrls())
                .build());

        // Map versions
        if (entity.getVersions() != null) {
            dto.setVersions(entity.getVersions().stream()
                    .map(this::versionToDTO)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    public PackVersionDTO versionToDTO(PackVersion entity) {
        if (entity == null) return null;
        return versionToDTOMapper.getDestination(entity);
    }

    public List<RebornPackDTO> entitiesToDTOs(List<RebornPack> entities) {
        return entities.stream()
                .map(this::entityToDTO)
                .collect(Collectors.toList());
    }

    public void updateEntityFromDTO(RebornPack entity, RebornPackDTO dto) {
        if (dto.getFormatType() != null) {
            entity.setFormatType(FormatType.valueOf(dto.getFormatType()));
        }
        if (dto.getDraftText() != null) {
            entity.setDraftText(dto.getDraftText());
        }
        if (dto.getAssignee() != null) {
            entity.setAssignee(dto.getAssignee());
        }
        if (dto.getDueDate() != null) {
            entity.setDueDate(dto.getDueDate());
        }

        // Update controls
        if (dto.getControls() != null) {
            PackControlsDTO controls = dto.getControls();
            if (controls.getTone() != null) {
                entity.setTone(ToneType.valueOf(controls.getTone()));
            }
            if (controls.getAudience() != null) {
                entity.setAudience(controls.getAudience());
            }
            if (controls.getCta() != null) {
                entity.setCta(controls.getCta());
            }
        }

        // Update checklist
        if (dto.getChecklist() != null) {
            PackChecklistDTO checklist = dto.getChecklist();
            if (checklist.getFactCheck() != null) {
                entity.setFactCheck(checklist.getFactCheck());
            }
            if (checklist.getRights() != null) {
                entity.setRights(checklist.getRights());
            }
            if (checklist.getSensitive() != null) {
                entity.setSensitive(checklist.getSensitive());
            }
            if (checklist.getEditorFinal() != null) {
                entity.setEditorFinal(checklist.getEditorFinal());
            }
        }

        // Update assets
        if (dto.getAssets() != null && dto.getAssets().getUrls() != null) {
            entity.getAssetUrls().clear();
            entity.getAssetUrls().addAll(dto.getAssets().getUrls());
        }
    }
}

