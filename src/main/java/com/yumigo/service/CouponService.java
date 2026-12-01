package com.yumigo.service;

import com.yumigo.dto.request.coupon.CouponApplyRequest;
import com.yumigo.dto.request.coupon.CouponRequest;
import com.yumigo.dto.response.coupon.CouponApplyResponse;
import com.yumigo.dto.response.coupon.CouponResponse;

import java.util.List;

public interface CouponService {

    CouponResponse createCoupon(CouponRequest request);

    List<CouponResponse> getAllCoupons();

    CouponResponse getCouponById(Long id);

    CouponResponse updateCoupon(Long id, CouponRequest request);

    void deleteCoupon(Long id);

    CouponApplyResponse applyCoupon(CouponApplyRequest request);
}
