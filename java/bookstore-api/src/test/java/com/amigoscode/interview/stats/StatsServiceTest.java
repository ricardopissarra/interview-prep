package com.amigoscode.interview.stats;

import com.amigoscode.interview.book.BookRepository;
import com.amigoscode.interview.stats.data.Rating;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private StatsService statsService;

    @Test
    void should_delegate_highest_rated_books_to_repository() {
        var ratings = List.of(new Rating("1984", 5.0));
        when(bookRepository.getTop5HighestRatedBooks()).thenReturn(ratings);

        assertThat(statsService.getHighestRatedBooks()).isEqualTo(ratings);
    }

    @Test
    void should_delegate_most_reviewed_books_to_repository() {
        var ratings = List.of(new Rating("Dune", 10.0));
        when(bookRepository.getMostReviewedBooks()).thenReturn(ratings);

        assertThat(statsService.getMostReviewedBooks()).isEqualTo(ratings);
    }

    @Test
    void should_delegate_average_rating_by_genre_to_repository() {
        var ratings = List.of(new Rating("Fantasy", 4.5));
        when(bookRepository.averageRatingByGenre()).thenReturn(ratings);

        assertThat(statsService.getAverageRatingByGenre()).isEqualTo(ratings);
    }

    @Test
    void should_aggregate_all_statistics() {
        var highestRated = List.of(new Rating("1984", 5.0));
        var mostReviewed = List.of(new Rating("Dune", 10.0));
        var averageByGenre = List.of(new Rating("Fantasy", 4.5));
        when(bookRepository.getTop5HighestRatedBooks()).thenReturn(highestRated);
        when(bookRepository.getMostReviewedBooks()).thenReturn(mostReviewed);
        when(bookRepository.averageRatingByGenre()).thenReturn(averageByGenre);

        var statistics = statsService.getAggregatedStatistics();

        assertThat(statistics.highestRatedBooks()).isEqualTo(highestRated);
        assertThat(statistics.mostReviewedBooks()).isEqualTo(mostReviewed);
        assertThat(statistics.averageRatingByGenre()).isEqualTo(averageByGenre);
    }

}
