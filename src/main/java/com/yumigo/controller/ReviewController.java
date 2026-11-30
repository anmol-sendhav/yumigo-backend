package com.yumigo.controller;

import com.yumigo.dto.common.PageResponse;
import com.yumigo.dto.request.review.CreateReviewRequest;
import com.yumigo.dto.response.review.ReviewResponse;
import com.yumigo.security.CustomUserDetails;
import com.yumigo.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/api/v1/reviews")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReviewResponse> create(
            @Valid @RequestBody CreateReviewRequest request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.create(principal.getId(), request));
    }

    @GetMapping("/api/v1/restaurants/{restaurantId}/reviews")
    public ResponseEntity<PageResponse<ReviewResponse>> list(
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reviewService.getRestaurantReviews(restaurantId, page, size));
    }
}
