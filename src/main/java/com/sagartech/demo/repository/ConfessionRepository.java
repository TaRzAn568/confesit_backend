package com.sagartech.demo.repository;

import com.sagartech.demo.entity.Confession;
import com.sagartech.demo.enums.Category;
import com.sagartech.demo.enums.ModerationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ConfessionRepository extends JpaRepository<Confession, Long> {

    Page<Confession> findByStatus(ModerationStatus status, Pageable pageable);

    Page<Confession> findByStatusAndCategory(
        ModerationStatus status, Category category, Pageable pageable
    );

    Page<Confession> findByStatusIn(List<ModerationStatus> statuses, Pageable pageable);

    Optional<Confession> findByIdAndStatus(Long id, ModerationStatus status);

    // For analytics/abuse detection (not exposed to public)
    List<Confession> findBySessionIdAndCreatedAtAfter(
        String sessionId, LocalDateTime after
    );

    List<Confession> findByIpHashAndCreatedAtAfter(
        String ipHash, LocalDateTime after
    );
}
