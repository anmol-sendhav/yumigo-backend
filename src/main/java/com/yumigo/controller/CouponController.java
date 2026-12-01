package com.yumigo.controller;

import com.yumigo.dto.request.coupon.CouponApplyRequest;
import com.yumigo.dto.request.coupon.CouponRequest;
import com.yumigo.dto.response.coupon.CouponApplyResponse;
import com.yumigo.dto.response.coupon.CouponResponse;
import com.yumigo.service.CouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @PostMapping
    public CouponResponse createCoupon(
         @Valid  @RequestBody CouponRequest request) {
        return couponService.createCoupon(request);
    }

    @GetMapping
    public List<CouponResponse> getAllCoupons() {
        return couponService.getAllCoupons();
    }

    @GetMapping("/{id}")
    public CouponResponse getCouponById(
            @PathVariable Long id) {
        return couponService.getCouponById(id);
    }

    @PutMapping("/{id}")
    public CouponResponse updateCoupon(
            @PathVariable Long id,@Valid
            @RequestBody CouponRequest request) {
        return couponService.updateCoupon(id, request);
    }


    @DeleteMapping("/{id}")
    public void deleteCoupon(@PathVariable Long id) {
        couponService.deleteCoupon(id);
    }

    @PostMapping("/apply")
    public CouponApplyResponse applyCoupon(
            @RequestBody CouponApplyRequest request) {
        return couponService.applyCoupon(request);
    }
}
