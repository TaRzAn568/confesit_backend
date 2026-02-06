package com.sagartech.demo.service;

import com.sagartech.demo.dto.request.SubmitConfessionRequest;
import com.sagartech.demo.dto.response.ConfessionResponse;
import com.sagartech.demo.dto.response.PagedResponse;
import com.sagartech.demo.entity.Confession;
import com.sagartech.demo.entity.Session;
import com.sagartech.demo.enums.Category;
import com.sagartech.demo.enums.IdentifierType;
import com.sagartech.demo.enums.ModerationStatus;
import com.sagartech.demo.exception.ConfessionNotFoundException;
import com.sagartech.demo.repository.ConfessionRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConfessionService {

    private final ConfessionRepository confessionRepository;
    private final SessionService sessionService;
    private final RateLimitService rateLimitService;
    private final HashingService hashingService;
    private final SpamDetectionService spamDetectionService;

    @Transactional
    public ConfessionResponse submitConfession(
        SubmitConfessionRequest request,
        String sessionToken,
        HttpServletRequest httpRequest
    ) {
        // Validate session
        Session session = sessionService.validateSession(sessionToken);

        // Extract and hash IP
        String ipAddress = extractIpAddress(httpRequest);
        String ipHash = hashingService.hashIpAddress(ipAddress);

        // Check rate limits (both session and IP)
        rateLimitService.checkRateLimit(sessionToken, IdentifierType.SESSION);
        rateLimitService.checkRateLimit(ipHash, IdentifierType.IP);

        // Spam detection
        boolean isPotentialSpam = spamDetectionService.detectSpam(request.getContent());
        ModerationStatus status = isPotentialSpam ? ModerationStatus.FLAGGED : ModerationStatus.PENDING;

        // Create confession
        Confession confession = Confession.builder()
            .content(request.getContent())
            .category(request.getCategory())
            .status(status)
            .sessionId(sessionToken)
            .ipHash(ipHash)
            .createdAt(LocalDateTime.now())
            .build();

        confession = confessionRepository.save(confession);

        log.info("Confession submitted: id={}, category={}, status={}",
            confession.getId(), confession.getCategory(), confession.getStatus());

        // Record rate limit
        rateLimitService.recordRequest(sessionToken, IdentifierType.SESSION);
        rateLimitService.recordRequest(ipHash, IdentifierType.IP);

        return ConfessionResponse.fromEntity(confession);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ConfessionResponse> getApprovedConfessions(
        int page, int size, Category category
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<Confession> confessionPage;
        if (category != null) {
            confessionPage = confessionRepository.findByStatusAndCategory(
                ModerationStatus.APPROVED, category, pageable
            );
        } else {
            confessionPage = confessionRepository.findByStatus(
                ModerationStatus.APPROVED, pageable
            );
        }

        List<ConfessionResponse> content = confessionPage.getContent().stream()
            .map(ConfessionResponse::fromEntity)
            .collect(Collectors.toList());

        return PagedResponse.<ConfessionResponse>builder()
            .content(content)
            .pageNumber(confessionPage.getNumber())
            .pageSize(confessionPage.getSize())
            .totalElements(confessionPage.getTotalElements())
            .totalPages(confessionPage.getTotalPages())
            .last(confessionPage.isLast())
            .build();
    }

    @Transactional(readOnly = true)
    public ConfessionResponse getApprovedConfessionById(Long id) {
        Confession confession = confessionRepository
            .findByIdAndStatus(id, ModerationStatus.APPROVED)
            .orElseThrow(() -> new ConfessionNotFoundException("Confession not found"));

        return ConfessionResponse.fromEntity(confession);
    }

    private String extractIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
