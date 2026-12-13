package com.amigoscode.interview.stats.data;

import java.util.List;

public record StatisticsResponse(
        List<Rating> highestRatedBooks,
        List<Rating> mostReviewedBooks,
        List<Rating> averageRatingByGenre
) {
}
