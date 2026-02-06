package com.sagartech.demo.service;

import com.sagartech.demo.entity.RateLimitEntry;
import com.sagartech.demo.enums.IdentifierType;
import com.sagartech.demo.exception.RateLimitExceededException;
import com.sagartech.demo.repository.RateLimitEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RateLimitService {

    private final RateLimitEntryRepository rateLimitRepository;

    // Configurable limits
    @Value("${app.ratelimit.window-minutes:60}")
    private int windowMinutes;

    @Value("${app.ratelimit.max-requests-per-session:5}")
    private int maxRequestsPerSession;

    @Value("${app.ratelimit.max-requests-per-ip:10}")
    private int maxRequestsPerIp;

    @Transactional
    public void checkRateLimit(String identifier, IdentifierType type) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime windowStart = now.minusMinutes(windowMinutes);

        int maxRequests = (type == IdentifierType.SESSION)
            ? maxRequestsPerSession
            : maxRequestsPerIp;

        Optional<RateLimitEntry> existingEntry = rateLimitRepository
            .findByIdentifierAndIdentifierTypeAndWindowStartAfter(
                identifier, type, windowStart
            );

        if (existingEntry.isPresent()) {
            RateLimitEntry entry = existingEntry.get();
            if (entry.getRequestCount() >= maxRequests) {
                long minutesUntilReset = Duration.between(now,
                    entry.getWindowStart().plusMinutes(windowMinutes)).toMinutes();
                throw new RateLimitExceededException(
                    String.format("Rate limit exceeded. Try again in %d minutes", minutesUntilReset)
                );
            }
        }
    }

    @Transactional
    public void recordRequest(String identifier, IdentifierType type) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime windowStart = now.minusMinutes(windowMinutes);

        Optional<RateLimitEntry> existingEntry = rateLimitRepository
            .findByIdentifierAndIdentifierTypeAndWindowStartAfter(
                identifier, type, windowStart
            );

        if (existingEntry.isPresent()) {
            RateLimitEntry entry = existingEntry.get();
            entry.setRequestCount(entry.getRequestCount() + 1);
            entry.setLastRequestAt(now);
            rateLimitRepository.save(entry);
        } else {
            RateLimitEntry newEntry = RateLimitEntry.builder()
                .identifier(identifier)
                .identifierType(type)
                .windowStart(now)
                .requestCount(1)
                .lastRequestAt(now)
                .build();
            rateLimitRepository.save(newEntry);
        }
    }

    // Cleanup old rate limit entries
    @Scheduled(cron = "0 0 3 * * ?") // Run at 3 AM daily
    @Transactional
    public void cleanupOldEntries() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(1);
        int deleted = rateLimitRepository.deleteByWindowStartBefore(cutoff);
        log.info("Cleaned up {} old rate limit entries", deleted);
    }
}
