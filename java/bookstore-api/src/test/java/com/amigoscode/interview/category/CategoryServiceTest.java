package com.amigoscode.interview.category;

import com.amigoscode.interview.book.BookService;
import com.amigoscode.interview.category.data.CategoryDto;
import com.amigoscode.interview.category.data.NewCategoryRequest;
import com.amigoscode.interview.category.data.UpdateCategoryRequest;
import com.amigoscode.interview.exception.ConstraintViolationException;
import com.amigoscode.interview.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private BookService bookService;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void should_return_categories_as_dtos() {
        Pageable pageable = PageRequest.of(0, 10);
        Category category = new Category("Fiction", "Novels");
        when(categoryRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(category), pageable, 1));

        var page = categoryService.getCategories(pageable);

        assertThat(page.getContent()).containsExactly(new CategoryDto("Fiction", "Novels"));
    }

    @Test
    void should_return_category_when_id_exists() {
        Category category = new Category("Fiction", "Novels");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        assertThat(categoryService.getCategoryById(1L)).isSameAs(category);
    }

    @Test
    void should_throw_not_found_when_category_id_missing() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.getCategoryById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Category with id 99 not found");
    }

    @Test
    void should_save_and_return_new_category() {
        var request = new NewCategoryRequest("Fiction", "Novels");
        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        var created = categoryService.createCategory(request);

        assertThat(created).isEqualTo(new CategoryDto("Fiction", "Novels"));
    }

    @Test
    void should_save_when_name_or_description_changed() {
        Category existing = new Category("Old Name", "Old description");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.save(existing)).thenReturn(existing);

        var updated = categoryService.updateCategory(new UpdateCategoryRequest("New Name", "Old description"), 1L);

        assertThat(updated).isEqualTo(new CategoryDto("New Name", "Old description"));
        verify(categoryRepository).save(existing);
    }

    @Test
    void should_not_save_when_nothing_changed() {
        Category existing = new Category("Same Name", "Same description");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));

        var updated = categoryService.updateCategory(new UpdateCategoryRequest("Same Name", "Same description"), 1L);

        assertThat(updated).isEqualTo(new CategoryDto("Same Name", "Same description"));
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void should_delete_category_without_books() {
        when(bookService.existsBookWithCategory(1L)).thenReturn(false);

        categoryService.deleteCategory(1L);

        verify(categoryRepository).deleteById(1L);
    }

    @Test
    void should_throw_when_deleting_category_with_books() {
        when(bookService.existsBookWithCategory(1L)).thenReturn(true);

        assertThatThrownBy(() -> categoryService.deleteCategory(1L))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("associated with at least one book");
        verify(categoryRepository, never()).deleteById(any());
    }

}
