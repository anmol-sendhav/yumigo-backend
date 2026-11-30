package com.yumigo.mapper;

import com.yumigo.dto.response.review.ReviewResponse;
import com.yumigo.entity.Review;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public ReviewResponse toResponse(Review r) {
        return new ReviewResponse(
                r.getId(),
                r.getOrder().getId(),
                r.getRestaurant().getId(),
                r.getCustomer().getName(),
                r.getRating(),
                r.getComment(),
                r.getCreatedAt());
    }
}
