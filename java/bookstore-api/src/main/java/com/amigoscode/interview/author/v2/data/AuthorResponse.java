package com.amigoscode.interview.author.v2.data;

import com.amigoscode.interview.author.Author;
import com.amigoscode.interview.book.Book;

import java.util.List;

public record AuthorResponse(
        Long id,
        String name,
        String bio,
        List<Book> books
) {
    public static AuthorResponse from(Author author) {
        return new AuthorResponse(
                author.getId(),
                author.getName(),
                author.getBio(),
                author.getBooks()
        );
    }
}
