package com.sagartech.demo.controller;

import com.sagartech.demo.dto.request.SubmitConfessionRequest;
import com.sagartech.demo.dto.response.ApiResponse;
import com.sagartech.demo.dto.response.ConfessionResponse;
import com.sagartech.demo.dto.response.PagedResponse;
import com.sagartech.demo.enums.Category;
import com.sagartech.demo.service.ConfessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/confessions")
@RequiredArgsConstructor
@Validated
public class ConfessionController {

    private final ConfessionService confessionService;

    /**
     * POST /api/v1/confessions
     * Submit a new confession
     * Header: X-Session-Token: uuid-here
     *
     * Request Body:
     * {
     *   "content": "This is my confession...",
     *   "category": "RELATIONSHIPS"
     * }
     *
     * Response: 201 Created
     * {
     *   "success": true,
     *   "message": "Confession submitted for moderation",
     *   "data": {
     *     "id": 123,
     *     "content": "This is my confession...",
     *     "category": "RELATIONSHIPS",
     *     "categoryDisplayName": "Relationships",
     *     "createdAt": "2026-02-06T10:30:00"
     *   }
     * }
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ConfessionResponse>> submitConfession(
        @RequestHeader("X-Session-Token") String sessionToken,
        @Valid @RequestBody SubmitConfessionRequest request,
        HttpServletRequest httpRequest
    ) {
        ConfessionResponse confession = confessionService.submitConfession(
            request, sessionToken, httpRequest
        );
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Confession submitted for moderation", confession));
    }

    /**
     * GET /api/v1/confessions
     * Get approved confessions (public endpoint)
     * Query params: page, size, category (optional)
     *
     * Response: 200 OK
     * {
     *   "success": true,
     *   "data": {
     *     "content": [...],
     *     "pageNumber": 0,
     *     "pageSize": 20,
     *     "totalElements": 100,
     *     "totalPages": 5,
     *     "last": false
     *   }
     * }
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ConfessionResponse>>> getConfessions(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) Category category
    ) {
        PagedResponse<ConfessionResponse> confessions = confessionService.getApprovedConfessions(
            page, size, category
        );
        return ResponseEntity.ok(ApiResponse.success(confessions));
    }

    /**
     * GET /api/v1/confessions/{id}
     * Get a single approved confession
     *
     * Response: 200 OK
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ConfessionResponse>> getConfession(
        @PathVariable Long id
    ) {
        ConfessionResponse confession = confessionService.getApprovedConfessionById(id);
        return ResponseEntity.ok(ApiResponse.success(confession));
    }

    /**
     * GET /api/v1/confessions/categories
     * Get all available categories
     *
     * Response: 200 OK
     * {
     *   "success": true,
     *   "data": [
     *     {"name": "RELATIONSHIPS", "displayName": "Relationships"},
     *     ...
     *   ]
     * }
     */
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<Map<String, String>>>> getCategories() {
        List<Map<String, String>> categories = Arrays.stream(Category.values())
            .map(cat -> Map.of("name", cat.name(), "displayName", cat.getDisplayName()))
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(categories));
    }
}
