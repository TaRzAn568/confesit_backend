package com.sagartech.demo.repository;

import com.sagartech.demo.entity.RateLimitEntry;
import com.sagartech.demo.enums.IdentifierType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface RateLimitEntryRepository extends JpaRepository<RateLimitEntry, Long> {

    Optional<RateLimitEntry> findByIdentifierAndIdentifierTypeAndWindowStartAfter(
        String identifier, IdentifierType type, LocalDateTime windowStart
    );

    @Modifying
    int deleteByWindowStartBefore(LocalDateTime cutoffDate);
}
