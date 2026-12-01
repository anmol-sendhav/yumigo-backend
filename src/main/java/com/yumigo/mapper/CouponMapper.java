package com.yumigo.mapper;

import com.yumigo.dto.request.coupon.CouponRequest;
import com.yumigo.dto.response.coupon.CouponResponse;
import com.yumigo.entity.Coupon;
import org.springframework.stereotype.Component;

@Component
public class CouponMapper {

    public Coupon toEntity(CouponRequest request) {

        Coupon coupon = new Coupon();
        coupon.setCode(request.code());
        coupon.setDescription(request.description());
        coupon.setDiscountType(request.discountType());
        coupon.setDiscountValue(request.discountValue());
        coupon.setMaxDiscount(request.maxDiscount());
        coupon.setMinOrderAmount(request.minOrderAmount());
        coupon.setValidFrom(request.validFrom());
        coupon.setValidTo(request.validTo());
        coupon.setUsageLimit(request.usageLimit());
        coupon.setIsActive(request.isActive());
        return coupon;
    }

    public CouponResponse toResponse(Coupon coupon) {
        return new CouponResponse(
                coupon.getId(),
                coupon.getCode(),
                coupon.getDescription(),
                coupon.getDiscountType(),
                coupon.getDiscountValue(),
                coupon.getMaxDiscount(),
                coupon.getMinOrderAmount(),
                coupon.getValidFrom(),
                coupon.getValidTo(),
                coupon.getUsageLimit(),
                coupon.getUsedCount(),
                coupon.getIsActive(),
                coupon.getCreatedAt(),
                coupon.getUpdatedAt()
        );
    }
}