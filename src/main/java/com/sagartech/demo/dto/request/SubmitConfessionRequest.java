package com.sagartech.demo.dto.request;

import com.sagartech.demo.enums.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmitConfessionRequest {
    @NotBlank(message = "Confession content cannot be empty")
    @Size(min = 10, max = 1000, message = "Confession must be between 10 and 1000 characters")
    private String content;

    @NotNull(message = "Category is required")
    private Category category;
}
