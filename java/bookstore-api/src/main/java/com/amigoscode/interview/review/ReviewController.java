package com.amigoscode.interview.review;

import com.amigoscode.interview.review.data.ReviewRequest;
import com.amigoscode.interview.review.data.ReviewResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// No service layer — repository injected directly (intentional issue)
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/book/{bookId}")
    public ResponseEntity<Page<ReviewResponse>> getReviewsByBookId(
            @PageableDefault(page = 0,size = 10, sort = "id") Pageable pageable,
            @PathVariable Long bookId
    ) {
        return ResponseEntity.ok(
                reviewService.getReviewByBookId(bookId, pageable)
        );
    }

    @PostMapping("/book/{bookId}")
    public ResponseEntity<ReviewResponse> createReview(
            @PathVariable Long bookId,
            @RequestBody @Valid ReviewRequest reviewRequest) {

        return new ResponseEntity<>(
                reviewService.createReview(reviewRequest, bookId),
                HttpStatus.CREATED
        );
    }

}
