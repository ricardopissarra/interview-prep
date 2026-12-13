package com.amigoscode.interview.book;

import com.amigoscode.interview.category.Category;
import com.amigoscode.interview.review.Review;
import com.amigoscode.interview.stats.data.Rating;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.cache.autoconfigure.CacheAutoConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

@DataJpaTest(properties = "spring.sql.init.mode=never")
@ImportAutoConfiguration(CacheAutoConfiguration.class)
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void should_return_true_when_book_has_category() {
        Category category = persistCategory("Fantasy");
        Book book = persistBook("Dune");
        book.addCategory(category);
        entityManager.flush();

        assertThat(bookRepository.existsWithCategoryId(category.getId())).isTrue();
    }

    @Test
    void should_return_false_when_no_book_has_category() {
        Category category = persistCategory("Fantasy");
        entityManager.flush();

        assertThat(bookRepository.existsWithCategoryId(category.getId())).isFalse();
    }

    @Test
    void should_rank_books_by_average_rating_descending() {
        Book high = persistBook("High Rated");
        persistReview(high, 5);
        persistReview(high, 5);
        Book low = persistBook("Low Rated");
        persistReview(low, 1);
        entityManager.flush();

        List<Rating> result = bookRepository.getTop5HighestRatedBooks();

        assertThat(result).extracting(Rating::label, Rating::value)
                .containsExactly(
                        tuple("High Rated", 5.0),
                        tuple("Low Rated", 1.0)
                );
    }

    @Test
    void should_rank_books_by_review_count_descending() {
        Book mostReviewed = persistBook("Most Reviewed");
        persistReview(mostReviewed, 4);
        persistReview(mostReviewed, 3);
        Book leastReviewed = persistBook("Least Reviewed");
        persistReview(leastReviewed, 5);
        entityManager.flush();

        List<Rating> result = bookRepository.getMostReviewedBooks();

        assertThat(result).extracting(Rating::label, Rating::value)
                .containsExactly(
                        tuple("Most Reviewed", 2.0),
                        tuple("Least Reviewed", 1.0)
                );
    }

    @Test
    void should_average_rating_by_genre() {
        Book sciFi1 = persistBook("Dune", "Science Fiction");
        persistReview(sciFi1, 4);
        Book sciFi2 = persistBook("Foundation", "Science Fiction");
        persistReview(sciFi2, 2);
        Book fantasy = persistBook("The Hobbit", "Fantasy");
        persistReview(fantasy, 5);
        entityManager.flush();

        List<Rating> result = bookRepository.averageRatingByGenre();

        assertThat(result).extracting(Rating::label, Rating::value)
                .containsExactlyInAnyOrder(
                        tuple("Science Fiction", 3.0),
                        tuple("Fantasy", 5.0)
                );
    }

    private Category persistCategory(String name) {
        Category category = new Category(name, "description");
        entityManager.persist(category);
        return category;
    }

    private Book persistBook(String title) {
        return persistBook(title, "Fiction");
    }

    private Book persistBook(String title, String genre) {
        Book book = new Book();
        book.setTitle(title);
        book.setGenre(genre);
        book.setIsbn("000-" + title.hashCode());
        book.setPrice(BigDecimal.TEN);
        book.setPublishedDate(LocalDate.now());
        entityManager.persist(book);
        return book;
    }

    private void persistReview(Book book, int rating) {
        Review review = new Review();
        review.setBook(book);
        review.setReviewerName("Reviewer");
        review.setContent("Content");
        review.setRating(rating);
        entityManager.persist(review);
    }

}
