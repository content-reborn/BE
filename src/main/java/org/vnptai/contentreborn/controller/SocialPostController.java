package org.vnptai.contentreborn.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.vnptai.contentreborn.dto.*;
import org.vnptai.contentreborn.service.SocialPostService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Social Posts", description = "API quản lý bài viết mạng xã hội và báo chí")
public class SocialPostController {

    private final SocialPostService service;

    // ==================== API 1: LẤY DANH SÁCH POSTS ====================

    @Operation(
            summary = "Lấy danh sách posts",
            description = "Tìm kiếm và lọc danh sách bài viết với phân trang"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Thành công",
                    content = @Content(schema = @Schema(implementation = PageResponse.class)))
    })
    @GetMapping
    public ResponseEntity<PageResponse<SocialPostResponse>> getPosts(
            @Parameter(description = "Tìm kiếm trong title, content, description")
            @RequestParam(required = false) String searchText,

            @Parameter(description = "Loại nguồn: media, np, news")
            @RequestParam(required = false) String dataSource,

            @Parameter(description = "Loại document: user_post, news, comment")
            @RequestParam(required = false) String docType,

            @Parameter(description = "Domain: facebook.com, dantri.com.vn, ...")
            @RequestParam(required = false) String domain,

            @Parameter(description = "Sentiment: positive, neutral, negative")
            @RequestParam(required = false) String senti,

            @Parameter(description = "Từ ngày (ISO format: 2024-10-01T00:00:00)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,

            @Parameter(description = "Đến ngày (ISO format: 2024-10-31T23:59:59)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,

            @Parameter(description = "Số trang (bắt đầu từ 0)")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Số records mỗi trang")
            @RequestParam(defaultValue = "20") int size) {

        PageResponse<SocialPostResponse> response = service.getPosts(
                searchText, dataSource, docType, domain, senti, fromDate, toDate, page, size);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Lấy chi tiết post theo docId",
            description = "Trả về thông tin chi tiết của một bài viết"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy bài viết")
    })
    @GetMapping("/{docId}")
    public ResponseEntity<SocialPostResponse> getByDocId(
            @Parameter(description = "Document ID của bài viết")
            @PathVariable String docId) {
        SocialPostResponse response = service.getByDocId(docId);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    // ==================== API 2: IMPORT DỮ LIỆU TỪ FILE ====================

    @Operation(
            summary = "Import dữ liệu từ JSON",
            description = """
                    Import dữ liệu bài viết từ file JSON với cấu trúc:
                    ```json
                    {
                      "success": true,
                      "data": [
                        {
                          "_index": "facebook_elastic_2024-10",
                          "_id": "xxx",
                          "_source": { "docId": "...", "title": "...", ... }
                        }
                      ]
                    }
                    ```
                    Các bài viết có docId đã tồn tại sẽ được bỏ qua.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Import thành công",
                    content = @Content(schema = @Schema(implementation = ImportResponse.class)))
    })
    @PostMapping("/import")
    public ResponseEntity<ImportResponse> importData(
            @Parameter(description = "Project ID để gán cho tất cả bài viết import")
            @RequestParam String projectId,
            @Parameter(description = "Category để gán cho tất cả bài viết import")
            @RequestParam(required = false) String category,
            @RequestBody ImportRequest request) {
        ImportResponse response = service.importData(projectId, category, request);
        return ResponseEntity.ok(response);
    }

    // ==================== FILTER OPTIONS ====================

    @Operation(
            summary = "Lấy danh sách filter options",
            description = "Trả về các giá trị có thể dùng để filter: dataSources, docTypes, domains, sentiments"
    )
    @GetMapping("/filters")
    public ResponseEntity<Map<String, List<String>>> getFilterOptions() {
        return ResponseEntity.ok(Map.of(
                "dataSources", service.getDataSources(),
                "docTypes", service.getDocTypes(),
                "domains", service.getDomains(),
                "sentiments", service.getSentiments()
        ));
    }
}
