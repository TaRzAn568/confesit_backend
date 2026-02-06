package com.sagartech.demo.service;

import com.sagartech.demo.dto.response.SessionResponse;
import com.sagartech.demo.entity.Session;
import com.sagartech.demo.exception.SessionExpiredException;
import com.sagartech.demo.exception.SessionNotFoundException;
import com.sagartech.demo.repository.SessionRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SessionService {

    private final SessionRepository sessionRepository;
    private final HashingService hashingService;

    @Value("${app.session.expiration-hours:24}")
    private int sessionExpirationHours;

    @Transactional
    public SessionResponse createSession(HttpServletRequest request) {
        String ipHash = hashingService.hashIpAddress(extractIpAddress(request));
        String sessionToken = UUID.randomUUID().toString();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusHours(sessionExpirationHours);

        Session session = Session.builder()
            .sessionToken(sessionToken)
            .ipHash(ipHash)
            .createdAt(now)
            .expiresAt(expiresAt)
            .lastActivityAt(now)
            .userAgent(request.getHeader("User-Agent"))
            .build();

        sessionRepository.save(session);

        log.info("Created new session: {}", sessionToken);

        return SessionResponse.builder()
            .sessionToken(sessionToken)
            .expiresAt(expiresAt)
            .build();
    }

    @Transactional
    public SessionResponse refreshSession(String sessionToken, HttpServletRequest request) {
        Session session = sessionRepository.findBySessionToken(sessionToken)
            .orElseThrow(() -> new SessionNotFoundException("Invalid session token"));

        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new SessionExpiredException("Session has expired");
        }

        // Validate IP hasn't changed (optional security measure)
        String currentIpHash = hashingService.hashIpAddress(extractIpAddress(request));
        if (!session.getIpHash().equals(currentIpHash)) {
            log.warn("IP mismatch for session: {}", sessionToken);
            // Could throw exception or create new session based on security policy
        }

        LocalDateTime newExpiresAt = LocalDateTime.now().plusHours(sessionExpirationHours);
        session.setExpiresAt(newExpiresAt);
        session.setLastActivityAt(LocalDateTime.now());
        sessionRepository.save(session);

        return SessionResponse.builder()
            .sessionToken(sessionToken)
            .expiresAt(newExpiresAt)
            .build();
    }

    public Session validateSession(String sessionToken) {
        Session session = sessionRepository.findBySessionToken(sessionToken)
            .orElseThrow(() -> new SessionNotFoundException("Invalid session token"));

        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new SessionExpiredException("Session has expired");
        }

        return session;
    }

    private String extractIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    // Scheduled cleanup of expired sessions
    @Scheduled(cron = "0 0 2 * * ?") // Run at 2 AM daily
    @Transactional
    public void cleanupExpiredSessions() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(7);
        int deleted = sessionRepository.deleteByExpiresAtBefore(cutoff);
        log.info("Cleaned up {} expired sessions", deleted);
    }
}
