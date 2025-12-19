package org.vnptai.contentreborn.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.vnptai.contentreborn.dto.*;
import org.vnptai.contentreborn.service.PackService;

import java.util.List;

@RestController
@RequestMapping("/api/packs")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PackController {

    private final PackService packService;

    @GetMapping
    public ResponseEntity<List<RebornPackDTO>> listPacks(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(packService.listPacks(status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RebornPackDTO> getPack(@PathVariable String id) {
        return packService.getPack(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<RebornPackDTO> createPack(@RequestBody CreatePackRequestDTO request) {
        RebornPackDTO created = packService.createPackFromContent(request.getContentId());
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RebornPackDTO> updatePack(
            @PathVariable String id,
            @RequestBody RebornPackDTO updateDTO) {
        RebornPackDTO updated = packService.updatePack(id, updateDTO);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<RebornPackDTO> updateStatus(
            @PathVariable String id,
            @RequestBody UpdateStatusRequestDTO request) {
        RebornPackDTO updated = packService.setPackStatus(id, request.getStatus());
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/versions")
    public ResponseEntity<RebornPackDTO> addVersion(
            @PathVariable String id,
            @RequestBody AddVersionRequestDTO request) {
        RebornPackDTO updated = packService.addVersion(id, request.getText(), request.getNote());
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/generate")
    public ResponseEntity<RebornPackDTO> generateDraft(
            @PathVariable String id,
            @RequestBody GenerateDraftRequestDTO request) {
        RebornPackDTO updated = packService.generateDraft(id, request);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}/export")
    public ResponseEntity<ExportPackDTO> exportPack(@PathVariable String id) {
        ExportPackDTO exported = packService.exportPack(id);
        return ResponseEntity.ok(exported);
    }
}

