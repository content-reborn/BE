package org.vnptai.contentreborn.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.vnptai.contentreborn.dto.ContentFilterDTO;
import org.vnptai.contentreborn.dto.ContentItemDTO;
import org.vnptai.contentreborn.service.ContentService;

import java.util.List;

@RestController
@RequestMapping("/api/contents")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ContentController {

    private final ContentService contentService;

    @GetMapping
    public ResponseEntity<List<ContentItemDTO>> listContents(
            @RequestParam(required = false) String searchText,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer minScore,
            @RequestParam(required = false) Integer maxScore,
            @RequestParam(required = false) String risk) {

        ContentFilterDTO filter = ContentFilterDTO.builder()
                .searchText(searchText)
                .category(category)
                .minScore(minScore)
                .maxScore(maxScore)
                .risk(risk)
                .build();

        return ResponseEntity.ok(contentService.listContents(filter));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContentItemDTO> getContent(@PathVariable String id) {
        return contentService.getContent(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/top")
    public ResponseEntity<List<ContentItemDTO>> getTopContents(
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(contentService.getTopContents(limit));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(contentService.getAllCategories());
    }
}

