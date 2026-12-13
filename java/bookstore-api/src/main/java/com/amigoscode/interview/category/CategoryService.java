package com.amigoscode.interview.category;

import com.amigoscode.interview.book.BookService;
import com.amigoscode.interview.category.data.CategoryDto;
import com.amigoscode.interview.category.data.NewCategoryRequest;
import com.amigoscode.interview.category.data.UpdateCategoryRequest;
import com.amigoscode.interview.exception.ConstraintViolationException;
import com.amigoscode.interview.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final BookService bookService;

    public CategoryService(CategoryRepository categoryRepository, BookService bookService) {
        this.categoryRepository = categoryRepository;
        this.bookService = bookService;
    }

    public Page<CategoryDto> getCategories(Pageable pageable) {
        return categoryRepository.findAll(pageable)
                .map(CategoryDto::from);
    }

    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Category with id " + id + " not found")
                );
    }

    public CategoryDto createCategory(NewCategoryRequest request) {
        Category category = new Category(
                request.name(),
                request.description()
        );

        var newCategory = categoryRepository.save(category);
        return CategoryDto.from(newCategory);
    }

    public CategoryDto updateCategory(UpdateCategoryRequest request, Long id) {
        var existingCategory = getCategoryById(id);
        boolean hasChanged = false;
        if (!existingCategory.getName().equals(request.name())) {
            existingCategory.setName(request.name());
            hasChanged = true;
        }

        if (!existingCategory.getDescription().equals(request.description())) {
            existingCategory.setDescription(request.description());
            hasChanged = true;
        }

        if (hasChanged) {
            return CategoryDto.from(categoryRepository.save(existingCategory));
        }

        return CategoryDto.from(existingCategory);
    }

    public void deleteCategory(Long id) {
        if (bookService.existsBookWithCategory(id)) {
            throw new ConstraintViolationException("Category with id " + id + " is associated with at least one book");
        }
        categoryRepository.deleteById(id);
    }
}
