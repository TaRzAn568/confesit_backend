package com.sagartech.demo.controller;

import com.sagartech.demo.dto.response.ApiResponse;
import com.sagartech.demo.dto.response.ConfessionResponse;
import com.sagartech.demo.dto.response.PagedResponse;
import com.sagartech.demo.service.ModerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/moderation")
@RequiredArgsConstructor
public class ModerationController {

    private final ModerationService moderationService;

    // TODO: Add admin authentication in future

    /**
     * GET /api/v1/admin/moderation/pending
     * Get all pending confessions for moderation
     */
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<PagedResponse<ConfessionResponse>>> getPendingConfessions(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        PagedResponse<ConfessionResponse> confessions =
            moderationService.getPendingConfessions(page, size);
        return ResponseEntity.ok(ApiResponse.success(confessions));
    }

    /**
     * POST /api/v1/admin/moderation/{id}/approve
     * Approve a confession
     */
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<Void>> approveConfession(@PathVariable Long id) {
        moderationService.approveConfession(id);
        return ResponseEntity.ok(ApiResponse.success("Confession approved", null));
    }

    /**
     * POST /api/v1/admin/moderation/{id}/reject
     * Reject a confession
     *
     * Request Body:
     * {
     *   "reason": "Violates community guidelines"
     * }
     */
    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<Void>> rejectConfession(
        @PathVariable Long id,
        @RequestBody Map<String, String> body
    ) {
        String reason = body.get("reason");
        moderationService.rejectConfession(id, reason);
        return ResponseEntity.ok(ApiResponse.success("Confession rejected", null));
    }
}
