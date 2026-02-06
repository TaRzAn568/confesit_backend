package com.sagartech.demo.service;

import com.sagartech.demo.dto.response.ConfessionResponse;
import com.sagartech.demo.dto.response.PagedResponse;
import com.sagartech.demo.entity.Confession;
import com.sagartech.demo.enums.ModerationStatus;
import com.sagartech.demo.exception.ConfessionNotFoundException;
import com.sagartech.demo.repository.ConfessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ModerationService {

    private final ConfessionRepository confessionRepository;

    @Transactional(readOnly = true)
    public PagedResponse<ConfessionResponse> getPendingConfessions(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").ascending());

        Page<Confession> confessionPage = confessionRepository.findByStatusIn(
            Arrays.asList(ModerationStatus.PENDING, ModerationStatus.FLAGGED),
            pageable
        );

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

    @Transactional
    public void approveConfession(Long id) {
        Confession confession = confessionRepository.findById(id)
            .orElseThrow(() -> new ConfessionNotFoundException("Confession not found"));

        confession.setStatus(ModerationStatus.APPROVED);
        confession.setApprovedAt(LocalDateTime.now());
        confessionRepository.save(confession);

        log.info("Confession approved: id={}", id);
    }

    @Transactional
    public void rejectConfession(Long id, String reason) {
        Confession confession = confessionRepository.findById(id)
            .orElseThrow(() -> new ConfessionNotFoundException("Confession not found"));

        confession.setStatus(ModerationStatus.REJECTED);
        confession.setModerationNote(reason);
        confessionRepository.save(confession);

        log.info("Confession rejected: id={}, reason={}", id, reason);
    }
}
