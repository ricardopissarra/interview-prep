package com.amigoscode.interview.category.data;

import jakarta.validation.constraints.NotBlank;

public record NewCategoryRequest(
        @NotBlank String name,
        @NotBlank String description
) {
}
