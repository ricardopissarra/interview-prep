package com.amigoscode.interview.category;

import com.amigoscode.interview.category.data.CategoryDto;
import com.amigoscode.interview.category.data.NewCategoryRequest;
import com.amigoscode.interview.category.data.UpdateCategoryRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<Page<CategoryDto>> getCategories(
            @PageableDefault(page = 0, size = 10, sort = "name") Pageable pageable
    ) {
        return ResponseEntity.ok(
                categoryService.getCategories(pageable)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryDto> getCategoryById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                CategoryDto.from(categoryService.getCategoryById(id))
        );
    }

    @PostMapping
    public ResponseEntity<CategoryDto> createCategory(
            @Valid @RequestBody NewCategoryRequest category
    ){
        return ResponseEntity.status(HttpStatus.CREATED).body(
                categoryService.createCategory(category)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryDto> updateCategory(
            @Valid @RequestBody UpdateCategoryRequest category,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                categoryService.updateCategory(category, id)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long id
    ) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
