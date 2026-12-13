package com.amigoscode.interview.review;

import com.amigoscode.interview.book.Book;
import com.amigoscode.interview.book.BookRepository;
import com.amigoscode.interview.exception.ResourceNotFoundException;
import com.amigoscode.interview.review.data.ReviewRequest;
import com.amigoscode.interview.review.data.ReviewResponse;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
                         BookRepository bookRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.bookRepository = bookRepository;
    }

    public Page<ReviewResponse> getReviewByBookId(Long bookId, Pageable pageable) {
        return reviewRepository.findByBookId(bookId, pageable)
                .map(ReviewResponse::from);
    }

    @CacheEvict(cacheNames = "stats", key = "'global'")
    public ReviewResponse createReview(ReviewRequest reviewRequest, long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));
        Review review = ReviewRequest.toReview(reviewRequest);
        review.setBook(book);
        return ReviewResponse.from(reviewRepository.save(review));
    }
}
