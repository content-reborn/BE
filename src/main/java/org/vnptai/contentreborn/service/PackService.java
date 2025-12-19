package org.vnptai.contentreborn.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vnptai.contentreborn.dto.*;
import org.vnptai.contentreborn.entity.*;
import org.vnptai.contentreborn.mapper.ContentMapper;
import org.vnptai.contentreborn.mapper.PackMapper;
import org.vnptai.contentreborn.repository.ContentItemRepository;
import org.vnptai.contentreborn.repository.RebornPackRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class PackService {

    private final RebornPackRepository packRepository;
    private final ContentItemRepository contentRepository;
    private final PackMapper packMapper;
    private final ContentMapper contentMapper;

    @Transactional(readOnly = true)
    public List<RebornPackDTO> listPacks(String status) {
        List<RebornPack> packs;
        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            PackStatus packStatus = PackStatus.valueOf(status);
            packs = packRepository.findByStatusOrderByUpdatedAtDesc(packStatus);
        } else {
            packs = packRepository.findAllByOrderByUpdatedAtDesc();
        }
        return packMapper.entitiesToDTOs(packs);
    }

    @Transactional(readOnly = true)
    public Optional<RebornPackDTO> getPack(String id) {
        return packRepository.findById(id)
                .map(packMapper::entityToDTO);
    }

    public RebornPackDTO createPackFromContent(String contentId) {
        // Verify content exists
        contentRepository.findById(contentId)
                .orElseThrow(() -> new IllegalArgumentException("Content not found: " + contentId));

        RebornPack pack = RebornPack.builder()
                .contentId(contentId)
                .status(PackStatus.DRAFT)
                .formatType(FormatType.SHORT_VIDEO)
                .assignee("Editor")
                .tone(ToneType.NEUTRAL)
                .audience("General readers")
                .cta("Follow for more")
                .draftText("")
                .factCheck(false)
                .rights(false)
                .sensitive(false)
                .editorFinal(false)
                .build();

        RebornPack saved = packRepository.save(pack);
        return packMapper.entityToDTO(saved);
    }

    public RebornPackDTO updatePack(String packId, RebornPackDTO updateDTO) {
        RebornPack pack = packRepository.findById(packId)
                .orElseThrow(() -> new IllegalArgumentException("Pack not found: " + packId));

        packMapper.updateEntityFromDTO(pack, updateDTO);

        RebornPack saved = packRepository.save(pack);
        return packMapper.entityToDTO(saved);
    }

    public RebornPackDTO setPackStatus(String packId, String status) {
        RebornPack pack = packRepository.findById(packId)
                .orElseThrow(() -> new IllegalArgumentException("Pack not found: " + packId));

        pack.setStatus(PackStatus.valueOf(status));

        RebornPack saved = packRepository.save(pack);
        return packMapper.entityToDTO(saved);
    }

    public RebornPackDTO addVersion(String packId, String text, String note) {
        RebornPack pack = packRepository.findById(packId)
                .orElseThrow(() -> new IllegalArgumentException("Pack not found: " + packId));

        int versionNumber = pack.getVersions().size() + 1;

        PackVersion version = PackVersion.builder()
                .pack(pack)
                .text(text)
                .note(note != null ? note : "v" + versionNumber)
                .build();

        pack.getVersions().add(version);
        pack.setDraftText(text); // Sync draft text

        RebornPack saved = packRepository.save(pack);
        return packMapper.entityToDTO(saved);
    }

    public RebornPackDTO generateDraft(String packId, GenerateDraftRequestDTO request) {
        RebornPack pack = packRepository.findById(packId)
                .orElseThrow(() -> new IllegalArgumentException("Pack not found: " + packId));

        ContentItem content = contentRepository.findById(pack.getContentId())
                .orElseThrow(() -> new IllegalArgumentException("Content not found: " + pack.getContentId()));

        // Update pack with new format and controls
        FormatType formatType = FormatType.valueOf(request.getFormatType());
        pack.setFormatType(formatType);

        if (request.getControls() != null) {
            if (request.getControls().getTone() != null) {
                pack.setTone(ToneType.valueOf(request.getControls().getTone()));
            }
            if (request.getControls().getAudience() != null) {
                pack.setAudience(request.getControls().getAudience());
            }
            if (request.getControls().getCta() != null) {
                pack.setCta(request.getControls().getCta());
            }
        }

        // Generate draft content
        String generated = generateDraftContent(content, pack);
        pack.setDraftText(generated);

        RebornPack saved = packRepository.save(pack);
        return packMapper.entityToDTO(saved);
    }

    private String generateDraftContent(ContentItem content, RebornPack pack) {
        List<String> reasons = content.getReasons();
        String reason1 = reasons != null && !reasons.isEmpty() ? reasons.get(0) : "";
        String reason2 = reasons != null && reasons.size() > 1 ? reasons.get(1) : "";
        String reason3 = reasons != null && reasons.size() > 2 ? reasons.get(2) : "";
        String excerptSnippet = content.getExcerpt() != null && content.getExcerpt().length() > 50
                ? content.getExcerpt().substring(0, 50)
                : content.getExcerpt();

        if (pack.getFormatType() == FormatType.SHORT_VIDEO) {
            return String.format("""
                    SHORT VIDEO SCRIPT — %s
                    
                    (Hook - Tone: %s)
                    Host: "Did you know that %s is changing forever? Here is why."
                    
                    (Beat 1)
                    %s
                    Context: %s...
                    
                    (Beat 2)
                    %s
                    
                    (Beat 3)
                    %s
                    
                    (CTA)
                    Target: %s
                    Action: "%s"
                    
                    Note: Verify facts & rights before publish.""",
                    content.getTitle(),
                    pack.getTone(),
                    content.getCategory(),
                    reason1,
                    excerptSnippet,
                    reason2,
                    reason3,
                    pack.getAudience(),
                    pack.getCta()
            );
        } else {
            return String.format("""
                    CAROUSEL — 5 SLIDES — %s
                    
                    Slide 1 (Hook)
                    Headline: %s
                    Sub: A guide for %s
                    
                    Slide 2 (Point 1)
                    %s
                    
                    Slide 3 (Point 2)
                    %s
                    
                    Slide 4 (Point 3)
                    %s
                    
                    Slide 5 (CTA)
                    "%s"
                    Read more at: %s
                    
                    Note: Verify facts & rights before publish.""",
                    content.getTitle(),
                    content.getTitle(),
                    pack.getAudience(),
                    reason1,
                    reason2,
                    reason3,
                    pack.getCta(),
                    content.getUrl()
            );
        }
    }

    public ExportPackDTO exportPack(String packId) {
        RebornPack pack = packRepository.findById(packId)
                .orElseThrow(() -> new IllegalArgumentException("Pack not found: " + packId));

        ContentItem content = contentRepository.findById(pack.getContentId())
                .orElse(null);

        return ExportPackDTO.builder()
                .exportedAt(LocalDateTime.now())
                .mvpVersion("1.0")
                .pack(packMapper.entityToDTO(pack))
                .content(content != null ? contentMapper.entityToDTO(content) : null)
                .build();
    }

    @Transactional(readOnly = true)
    public DashboardStatsDTO getStats() {
        return DashboardStatsDTO.builder()
                .totalContent(contentRepository.count())
                .drafts(packRepository.countByStatus(PackStatus.DRAFT))
                .approved(packRepository.countByStatus(PackStatus.APPROVED))
                .build();
    }
}

