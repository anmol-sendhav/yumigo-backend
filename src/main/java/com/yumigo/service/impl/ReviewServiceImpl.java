package com.yumigo.service.impl;

import com.yumigo.dto.common.PageResponse;
import com.yumigo.dto.request.review.CreateReviewRequest;
import com.yumigo.dto.response.review.ReviewResponse;
import com.yumigo.entity.CustomerOrder;
import com.yumigo.entity.Restaurant;
import com.yumigo.entity.Review;
import com.yumigo.enums.OrderStatus;
import com.yumigo.enums.RestaurantStatus;
import com.yumigo.enums.UserStatus;
import com.yumigo.exception.BadRequestException;
import com.yumigo.exception.DuplicateResourceException;
import com.yumigo.exception.ResourceNotFoundException;
import com.yumigo.mapper.ReviewMapper;
import com.yumigo.repository.CustomerOrderRepository;
import com.yumigo.repository.RestaurantRepository;
import com.yumigo.repository.ReviewRepository;
import com.yumigo.repository.UserRepository;
import com.yumigo.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final CustomerOrderRepository customerOrderRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final ReviewMapper reviewMapper;

    @Override
    @Transactional
    public ReviewResponse create(Long customerId, CreateReviewRequest request) {
      CustomerOrder customerOrder = customerOrderRepository.findByIdAndCustomerId(request.orderId(),customerId)
              .orElseThrow(() -> new ResourceNotFoundException("Order " , request.orderId()));

      if(customerOrder.getStatus() != OrderStatus.DELIVERED){
          throw new BadRequestException("You can only review a delivered order");
      }

      if(reviewRepository.existsByOrderId(request.orderId())){
          throw new DuplicateResourceException("OrderId is already exist");
      }

        Restaurant restaurant = customerOrder.getRestaurant();

      Review review = new Review();
      review.setComment(request.comment());
      review.setCustomer(customerOrder.getCustomer());
      review.setOrder(customerOrder);
      review.setRating(request.rating());
      review.setRestaurant(restaurant);

      Review saved = reviewRepository.save(review);

      Double average = reviewRepository.findAverageRating(restaurant.getId());
      restaurant.setAvgRating(BigDecimal.valueOf(average).setScale(1, RoundingMode.HALF_UP));
        return reviewMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getRestaurantReviews(Long restaurantId, int page, int size) {
     restaurantRepository.findByIdAndStatus(restaurantId,RestaurantStatus.ACTIVE)
             .orElseThrow(() -> new ResourceNotFoundException("Restaurant " ,restaurantId));

        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
        return PageResponse.from(
                reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId,pageable)
                        .map(reviewMapper::toResponse));
    }
}
