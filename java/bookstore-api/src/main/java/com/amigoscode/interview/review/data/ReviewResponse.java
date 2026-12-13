package com.amigoscode.interview.review.data;

import com.amigoscode.interview.review.Review;

public record ReviewResponse(
        Long id,
        String reviewerName,
        String content,
        Integer rating
) {
    public static ReviewResponse from(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getReviewerName(),
                review.getContent(),
                review.getRating()
        );
    }
}
