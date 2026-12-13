package com.amigoscode.interview.author;

import com.amigoscode.interview.exception.ConstraintViolationException;
import com.amigoscode.interview.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthorServiceTest {

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private AuthorService authorService;

    @Test
    void should_return_all_authors() {
        var authors = List.of(author(1L, "Jane"), author(2L, "John"));
        when(authorRepository.findAll()).thenReturn(authors);

        assertThat(authorService.getAllAuthors()).isEqualTo(authors);
    }

    @Test
    void should_return_author_when_id_exists() {
        var author = author(1L, "Jane");
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));

        assertThat(authorService.getAuthorById(1L)).isSameAs(author);
    }

    @Test
    void should_throw_not_found_when_author_id_missing() {
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authorService.getAuthorById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Author not found with id: 99");
    }

    @Test
    void should_set_created_at_when_creating_author() {
        var author = author(null, "Jane");
        when(authorRepository.save(any(Author.class))).thenAnswer(inv -> inv.getArgument(0));
        var before = LocalDateTime.now();

        var created = authorService.createAuthor(author);

        assertThat(created.getCreatedAt()).isNotNull().isAfterOrEqualTo(before);
        verify(authorRepository).save(author);
    }

    @Test
    void should_update_only_name_and_bio() {
        var createdAt = LocalDateTime.of(2020, 1, 1, 0, 0);
        var existing = new Author(1L, "Old", "Old bio", createdAt, new ArrayList<>());
        var changes = new Author(42L, "New", "New bio", LocalDateTime.now(), new ArrayList<>());
        when(authorRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(authorRepository.save(existing)).thenReturn(existing);

        var updated = authorService.updateAuthor(1L, changes);

        assertThat(updated.getId()).isEqualTo(1L);
        assertThat(updated.getName()).isEqualTo("New");
        assertThat(updated.getBio()).isEqualTo("New bio");
        assertThat(updated.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void should_not_save_when_updating_missing_author() {
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authorService.updateAuthor(99L, author(null, "New")))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(authorRepository, never()).save(any());
    }

    @Test
    void should_delete_existing_author() {
        var author = author(1L, "Jane");
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));

        authorService.deleteAuthor(1L);

        verify(authorRepository).delete(author);
    }

    @Test
    void should_throw_not_found_when_deleting_missing_author() {
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authorService.deleteAuthor(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(authorRepository, never()).delete(any());
    }

    @Test
    void should_translate_integrity_violation_when_author_has_books() {
        var author = author(1L, "Jane");
        var cause = new DataIntegrityViolationException("fk");
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        doThrow(cause).when(authorRepository).delete(author);

        assertThatThrownBy(() -> authorService.deleteAuthor(1L))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("has books associated")
                .hasCause(cause);
    }

    private static Author author(Long id, String name) {
        return new Author(id, name, "bio", null, new ArrayList<>());
    }
}
