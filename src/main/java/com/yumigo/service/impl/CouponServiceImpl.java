package com.yumigo.service.impl;

import com.yumigo.dto.request.coupon.CouponApplyRequest;
import com.yumigo.dto.request.coupon.CouponRequest;
import com.yumigo.dto.response.coupon.CouponApplyResponse;
import com.yumigo.dto.response.coupon.CouponResponse;
import com.yumigo.entity.Coupon;
import com.yumigo.enums.CouponType;
import com.yumigo.exception.CouponNotApplicableException;
import com.yumigo.exception.CouponNotFoundException;
import com.yumigo.mapper.CouponMapper;
import com.yumigo.repository.CouponRepository;
import com.yumigo.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final CouponMapper couponMapper;


    @Override
    public CouponResponse createCoupon(CouponRequest request) {

        validateCouponRequest(request);
        Coupon coupon = couponMapper.toEntity(request);
        Coupon savedCoupon = couponRepository.save(coupon);
        return couponMapper.toResponse(savedCoupon);
    }

    @Override
    public List<CouponResponse> getAllCoupons() {
        return couponRepository.findAll()
                .stream()
                .map(couponMapper::toResponse)
                .toList();
    }

    @Override
    public CouponResponse getCouponById(Long id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(()-> new CouponNotFoundException("Coupon not Found"));
        return couponMapper.toResponse(coupon);
    }

    @Override
    public CouponResponse updateCoupon(Long id, CouponRequest request) {

        validateCouponRequest(request);

        Coupon existingCoupon = couponRepository.findById(id)
                .orElseThrow(()-> new CouponNotFoundException("Coupon Not Found"));

        existingCoupon.setCode(request.code());
        existingCoupon.setDescription(request.description());
        existingCoupon.setDiscountType(request.discountType());
        existingCoupon.setDiscountValue(request.discountValue());
        existingCoupon.setIsActive(request.isActive());
        existingCoupon.setMaxDiscount(request.maxDiscount());
        existingCoupon.setMinOrderAmount(request.minOrderAmount());
        existingCoupon.setUsageLimit(request.usageLimit());
        existingCoupon.setValidFrom(request.validFrom());
        existingCoupon.setValidTo(request.validTo());

        Coupon updatedCoupon = couponRepository.save(existingCoupon);
        return couponMapper.toResponse(updatedCoupon);
    }

    @Override
    public void deleteCoupon(Long id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new CouponNotFoundException("Coupon not found"));
        couponRepository.delete(coupon);
    }

    @Override
    public CouponApplyResponse applyCoupon(CouponApplyRequest request) {
            Coupon coupon = couponRepository.findByCodeIgnoreCase(request.couponCode())
                    .orElseThrow(() -> new CouponNotFoundException(
                            "Coupon not found: " + request.couponCode()));

            BigDecimal orderAmount = request.orderAmount();

            if (orderAmount == null || orderAmount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new CouponNotApplicableException("Order amount must be greater than zero");
            }

            if (Boolean.FALSE.equals(coupon.getIsActive())) {
                throw new CouponNotApplicableException("Coupon is inactive");
            }

            LocalDateTime now = LocalDateTime.now();

            if (now.isBefore(coupon.getValidFrom()) || now.isAfter(coupon.getValidTo())) {
                throw new CouponNotApplicableException("Coupon is outside its validity period");
            }

            if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit()) {
                throw new CouponNotApplicableException("Coupon usage limit has been reached");
            }

            if (orderAmount.compareTo(coupon.getMinOrderAmount()) < 0) {
             throw new CouponNotApplicableException("Minimum order amount is " + coupon.getMinOrderAmount());
            }

            BigDecimal discountAmount;

            if (coupon.getDiscountType() == CouponType.PERCENT) {

                if (coupon.getDiscountValue().compareTo(BigDecimal.ZERO) <= 0 ||
                        coupon.getDiscountValue().compareTo(new BigDecimal("100")) > 0) {
                    throw new CouponNotApplicableException(
                            "Percentage discount must be greater than 0 and at most 100");
                }

                discountAmount = orderAmount
                        .multiply(coupon.getDiscountValue())
                        .divide(new BigDecimal("100"), 2,
                                java.math.RoundingMode.HALF_UP);

                if (coupon.getMaxDiscount() != null && discountAmount.compareTo(coupon.getMaxDiscount()) > 0) {
                    discountAmount = coupon.getMaxDiscount();
                }

            } else if (coupon.getDiscountType() == CouponType.FLAT) {
                discountAmount = coupon.getDiscountValue();

            } else {
                throw new CouponNotApplicableException("Unsupported coupon type");
            }

            if (discountAmount.compareTo(orderAmount) > 0) {
                discountAmount = orderAmount;
            }

            BigDecimal finalAmount = orderAmount.subtract(discountAmount);

        return new CouponApplyResponse(
                coupon.getCode(),
                orderAmount,
                discountAmount,
                finalAmount,
                "Coupon applied successfully");
        }

    private void validateCouponRequest(CouponRequest request) {

        if (request.validTo().isBefore(request.validFrom())) {
            throw new CouponNotApplicableException("Coupon expiry date must be after the start date");
        }

        if (request.discountType() == CouponType.PERCENT && request.discountValue().compareTo(
                new BigDecimal("100")) > 0) {
            throw new CouponNotApplicableException("Percentage discount cannot exceed 100");
        }

        if (request.maxDiscount() != null && request.discountType() != CouponType.PERCENT) {
            throw new CouponNotApplicableException("Maximum discount is only applicable for percentage coupons");
        }
    }
    }