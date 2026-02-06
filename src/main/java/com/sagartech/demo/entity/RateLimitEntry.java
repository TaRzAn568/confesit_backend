package com.sagartech.demo.entity;

import com.sagartech.demo.enums.IdentifierType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "rate_limits", indexes = {
    @Index(name = "idx_identifier_window", columnList = "identifier,windowStart"),
    @Index(name = "idx_window_start", columnList = "windowStart")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RateLimitEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String identifier; // sessionId or ipHash

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IdentifierType identifierType; // SESSION or IP

    @Column(nullable = false)
    private LocalDateTime windowStart;

    @Column(nullable = false)
    private Integer requestCount;

    @Column(nullable = false)
    private LocalDateTime lastRequestAt;
}
