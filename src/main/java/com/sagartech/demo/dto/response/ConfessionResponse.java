package com.sagartech.demo.dto.response;

import com.sagartech.demo.entity.Confession;
import com.sagartech.demo.enums.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
public class ConfessionResponse {
    private Long id;
    private String content;
    private Category category;
    private String categoryDisplayName;
    private LocalDateTime createdAt;

    // Static factory method to ensure anonymity
    public static ConfessionResponse fromEntity(Confession confession) {
        return ConfessionResponse.builder()
            .id(confession.getId())
            .content(confession.getContent())
            .category(confession.getCategory())
            .categoryDisplayName(confession.getCategory().getDisplayName())
            .createdAt(confession.getCreatedAt())
            .build();
    }
}
