package com.amigoscode.interview.review.data;

import com.amigoscode.interview.review.Review;
import jakarta.validation.constraints.*;

public record ReviewRequest(
        @NotBlank String reviewerName,
        @NotBlank String content,
        @NotNull @Min(0) @Max(5) Integer rating
) {

    public static Review toReview(ReviewRequest reviewRequest) {
        Review review = new Review();
        review.setReviewerName(reviewRequest.reviewerName());
        review.setContent(reviewRequest.content());
        review.setRating(reviewRequest.rating());
        return review;
    }
}
