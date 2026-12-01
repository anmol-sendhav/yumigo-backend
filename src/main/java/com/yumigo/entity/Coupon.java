package com.yumigo.entity;

import com.yumigo.enums.CouponType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupons")
@Getter
@Setter
@NoArgsConstructor
public class Coupon extends BaseEntity {

   @Column(nullable = false, unique = true, length = 50)
   private String code;

   @Column(length = 255)
   private String description;

   @Enumerated(EnumType.STRING)
   @Column(nullable = false, length = 20)
   private CouponType discountType;

   @Column(nullable = false, precision = 10, scale = 2)
   private BigDecimal discountValue;

   @Column(precision = 10, scale = 2)
   private BigDecimal maxDiscount;

   @Column(nullable = false, precision = 10, scale = 2)
   private BigDecimal minOrderAmount = BigDecimal.ZERO;

   @Column(nullable = false)
   private LocalDateTime validFrom;

   @Column(nullable = false)
   private LocalDateTime validTo;

   private Integer usageLimit;

   @Column(nullable = false)
   private Integer usedCount = 0;

   @Column(nullable = false)
   private Boolean isActive = true;
}