package com.amigoscode.interview.book.data;

import com.amigoscode.interview.book.Book;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookCreationRequest(
        @NotBlank String title,
        @NotBlank @Size(min = 10, max = 13) String isbn,
        @NotBlank String genre,
        @NotNull @Positive BigDecimal price,
        @NotNull LocalDate publishedDate
) {

    public static Book toBook(BookCreationRequest bookCreationRequest) {
        Book book = new Book();
        book.setTitle(bookCreationRequest.title());
        book.setIsbn(bookCreationRequest.isbn());
        book.setGenre(bookCreationRequest.genre());
        book.setPrice(bookCreationRequest.price());
        book.setPublishedDate(bookCreationRequest.publishedDate());
        return book;
    }
}
