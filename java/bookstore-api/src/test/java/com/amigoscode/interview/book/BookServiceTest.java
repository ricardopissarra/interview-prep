package com.amigoscode.interview.book;

import com.amigoscode.interview.book.data.BookCreationRequest;
import com.amigoscode.interview.exception.ConstraintViolationException;
import com.amigoscode.interview.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void should_return_all_books() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("id").ascending());
        List<Book> books = List.of(new Book(), new Book());
        Page<Book> page = new PageImpl<>(books, pageable, 1);
        when(bookRepository.findAll(pageable)).thenReturn(page);

        assertThat(bookService.getAllBooks(pageable)).isEqualTo(page);
    }

    @Test
    void should_map_request_to_book_and_save() {
        var request = new BookCreationRequest(
                "Clean Code", "9780132350884", "Software", new BigDecimal("39.99"), LocalDate.of(2008, 8, 1));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        bookService.createBook(request);

        var captor = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(captor.capture());
        var saved = captor.getValue();
        assertThat(saved.getId()).isNull();
        assertThat(saved.getTitle()).isEqualTo("Clean Code");
        assertThat(saved.getIsbn()).isEqualTo("9780132350884");
        assertThat(saved.getGenre()).isEqualTo("Software");
        assertThat(saved.getPrice()).isEqualByComparingTo("39.99");
        assertThat(saved.getPublishedDate()).isEqualTo(LocalDate.of(2008, 8, 1));
        assertThat(saved.getAuthor()).isNull();
    }

    @Test
    void should_return_book_when_id_exists() {
        var book = new Book();
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThat(bookService.getBookById(1L)).isSameAs(book);
    }

    @Test
    void should_throw_not_found_when_book_id_missing() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Book with id 99 not found");
    }

    @Test
    void should_delegate_search_to_repository() {
        var books = List.of(new Book());
        when(bookRepository.searchBooksByParameters("dune", "fantasy", "herbert")).thenReturn(books);

        assertThat(bookService.searchBooks("dune", "fantasy", "herbert")).isEqualTo(books);
    }

    @Test
    void should_delete_book_by_id() {
        bookService.deleteBook(1L);

        verify(bookRepository).deleteById(1L);
    }

    @Test
    void should_translate_integrity_violation_when_book_has_reviews() {
        var cause = new DataIntegrityViolationException("fk");
        doThrow(cause).when(bookRepository).deleteById(1L);

        assertThatThrownBy(() -> bookService.deleteBook(1L))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("reviews associated")
                .hasCause(cause);
    }
}
