package com.amigoscode.interview.book;

import com.amigoscode.interview.book.data.BookCreationRequest;
import com.amigoscode.interview.exception.ResourceNotFoundException;
import com.amigoscode.interview.exception.ConstraintViolationException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@CacheConfig(cacheNames = "books")
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Cacheable(cacheNames = "bookPages",
    key = "#pageable.pageNumber + '-' + #pageable.pageSize + '-' + #pageable.sort")
    public Page<Book> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    @CacheEvict(cacheNames = "bookPages", allEntries = true)
    @Transactional
    public Book createBook(BookCreationRequest bookRequest) {
        return bookRepository.save(BookCreationRequest.toBook(bookRequest));
    }

    @Caching(evict = {
            @CacheEvict(cacheNames = "bookPages", allEntries = true),
            @CacheEvict(cacheNames = "books", key = "#id")
    })
    public void deleteBook(Long id) {
        try {
            log.info("Delete book with id {}", id);
            bookRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new ConstraintViolationException("Unable to delete book, because it contains reviews associated with this book", e);
        }
    }

    @Cacheable(key = "#id")
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book with id " + id + " not found"));
    }

    public List<Book> searchBooks(String title, String genre, String authorName) {
        return bookRepository.searchBooksByParameters(title, genre, authorName);
    }

    public boolean existsBookWithCategory(Long id) {
        return bookRepository.existsWithCategoryId(id);
    }
}
