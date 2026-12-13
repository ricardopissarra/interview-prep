package com.amigoscode.interview.review;

import com.amigoscode.interview.book.Book;
import com.amigoscode.interview.book.BookRepository;
import com.amigoscode.interview.exception.ResourceNotFoundException;
import com.amigoscode.interview.review.data.ReviewRequest;
import com.amigoscode.interview.review.data.ReviewResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private ReviewService reviewService;

    @Test
    void should_map_reviews_of_book_to_responses() {
        Pageable pageable = PageRequest.of(0, 10);
        var review = new Review(1L, "Alice", "Great", 5, null, new Book());
        when(reviewRepository.findByBookId(1L, pageable)).thenReturn(new PageImpl<>(List.of(review), pageable, 1));

        var page = reviewService.getReviewByBookId(1L, pageable);

        assertThat(page.getContent()).containsExactly(new ReviewResponse(1L, "Alice", "Great", 5));
        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    void should_attach_book_and_save_review() {
        var book = new Book();
        book.setId(1L);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> {
            Review r = inv.getArgument(0);
            r.setId(10L);
            return r;
        });

        var response = reviewService.createReview(new ReviewRequest("Alice", "Great", 5), 1L);

        var captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewRepository).save(captor.capture());
        assertThat(captor.getValue().getBook()).isSameAs(book);
        assertThat(response).isEqualTo(new ReviewResponse(10L, "Alice", "Great", 5));
    }

    @Test
    void should_throw_not_found_when_reviewing_missing_book() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reviewService.createReview(new ReviewRequest("Alice", "Great", 5), 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Book not found with id: 99");
        verify(reviewRepository, never()).save(any());
    }
}
