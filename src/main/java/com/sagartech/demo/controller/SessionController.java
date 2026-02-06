package com.sagartech.demo.controller;

import com.sagartech.demo.dto.response.ApiResponse;
import com.sagartech.demo.dto.response.SessionResponse;
import com.sagartech.demo.service.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    /**
     * POST /api/v1/sessions
     * Creates a new anonymous session
     *
     * Response: 201 Created
     * {
     *   "success": true,
     *   "data": {
     *     "sessionToken": "uuid-here",
     *     "expiresAt": "2026-02-13T10:30:00"
     *   }
     * }
     */
    @PostMapping
    public ResponseEntity<ApiResponse<SessionResponse>> createSession(
        HttpServletRequest request
    ) {
        SessionResponse session = sessionService.createSession(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(session));
    }

    /**
     * POST /api/v1/sessions/refresh
     * Refreshes an existing session
     * Header: X-Session-Token: uuid-here
     *
     * Response: 200 OK
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<SessionResponse>> refreshSession(
        @RequestHeader("X-Session-Token") String sessionToken,
        HttpServletRequest request
    ) {
        SessionResponse session = sessionService.refreshSession(sessionToken, request);
        return ResponseEntity.ok(ApiResponse.success(session));
    }
}
