package com.amigoscode.interview.book;

import com.amigoscode.interview.book.data.BookCreationRequest;
import com.amigoscode.interview.stats.StatsService;
import com.amigoscode.interview.stats.data.StatisticsResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;
    private final StatsService statsService;

    public BookController(BookService bookService, StatsService statsService) {
        this.bookService = bookService;
        this.statsService = statsService;
    }

    // Returns entities directly — no DTOs (intentional issue)
    @GetMapping
    public ResponseEntity<Page<Book>> getAllBooks(
            @PageableDefault(page = 0,size = 10, sort = "id") Pageable pageable
    ) {
        return ResponseEntity.ok(bookService.getAllBooks(pageable));
    }

    // No input validation (intentional issue)
    @PostMapping
    public ResponseEntity<Book> createBook(@RequestBody @Valid BookCreationRequest bookCreationRequest) {
        Book created = bookService.createBook(bookCreationRequest);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getBook(@PathVariable Long id) {
             return ResponseEntity.ok(bookService.getBookById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Book>> searchBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String authorName
    ) {
        return ResponseEntity.ok(bookService.searchBooks(title, genre, authorName));
    }

    @GetMapping("/stats")
    public ResponseEntity<StatisticsResponse> getStats() {
        return ResponseEntity.ok(
                statsService.getAggregatedStatistics()
        );
    }
}
