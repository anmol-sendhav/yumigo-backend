package com.yumigo.dto.response.coupon;

import java.math.BigDecimal;

public record CouponApplyResponse(
        String couponCode,
        BigDecimal orderAmount,
        BigDecimal discountAmount,
        BigDecimal finalAmount,
        String message
) {
}
