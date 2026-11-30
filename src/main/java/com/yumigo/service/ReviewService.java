package com.yumigo.service;

import com.yumigo.dto.common.PageResponse;
import com.yumigo.dto.request.review.CreateReviewRequest;
import com.yumigo.dto.response.review.ReviewResponse;

public interface ReviewService {

    ReviewResponse create(Long customerId, CreateReviewRequest request);
    PageResponse<ReviewResponse> getRestaurantReviews(Long restaurantId, int page, int size);
}
