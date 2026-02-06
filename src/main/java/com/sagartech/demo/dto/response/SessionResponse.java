package com.sagartech.demo.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
public class SessionResponse {
    private String sessionToken;
    private LocalDateTime expiresAt;
}
