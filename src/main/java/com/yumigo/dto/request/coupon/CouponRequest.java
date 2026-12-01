package com.yumigo.dto.request.coupon;

import com.yumigo.enums.CouponType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CouponRequest (

    @NotBlank(message = "Coupon code is required")
    @Size(max = 50)
    String code,

    @Size(max = 255)
    String description,

    @NotNull
    CouponType discountType,

    @NotNull
    @DecimalMin(value = "0.01")
    BigDecimal discountValue,

    @DecimalMin(value = "0.00")
    BigDecimal maxDiscount,

    @NotNull
    @DecimalMin(value = "0.00")
    BigDecimal minOrderAmount,

    @NotNull
    LocalDateTime validFrom,

    @NotNull
    LocalDateTime validTo,

    @Min(1)
    Integer usageLimit,

    @NotNull
    Boolean isActive
){}
