package com.amigoscode.interview.category.data;

import com.amigoscode.interview.category.Category;

public record CategoryDto(
        String name,
        String description
){
    public static CategoryDto from(Category category) {
        return new CategoryDto(category.getName(), category.getDescription());
    }
}
