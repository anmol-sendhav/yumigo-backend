package com.yumigo.dto.request.coupon;

import java.math.BigDecimal;

public record CouponApplyRequest(
        String couponCode,
        BigDecimal orderAmount
) {}
