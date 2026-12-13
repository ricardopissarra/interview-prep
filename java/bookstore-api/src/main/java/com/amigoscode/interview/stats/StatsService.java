package com.amigoscode.interview.stats;

import com.amigoscode.interview.book.BookRepository;
import com.amigoscode.interview.stats.data.Rating;
import com.amigoscode.interview.stats.data.StatisticsResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatsService {

    private final BookRepository bookRepository;

    public StatsService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }


    public List<Rating> getHighestRatedBooks() {
        return bookRepository.getTop5HighestRatedBooks();
    }

    public List<Rating> getMostReviewedBooks() {
        return bookRepository.getMostReviewedBooks();
    }

    public List<Rating> getAverageRatingByGenre() {
        return bookRepository.averageRatingByGenre();
    }

    @Cacheable(cacheNames = "stats", key = "'global'")
    public StatisticsResponse getAggregatedStatistics() {
        return new StatisticsResponse(
                getHighestRatedBooks(),
                getMostReviewedBooks(),
                getAverageRatingByGenre()
        );
    }
}
