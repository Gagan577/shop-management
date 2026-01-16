package com.shopmanagement.repository;

import com.shopmanagement.entity.Coupon;
import com.shopmanagement.entity.Coupon.DiscountType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {
    
    Optional<Coupon> findByCode(String code);
    
    List<Coupon> findByIsActiveTrue();
    
    List<Coupon> findByDiscountType(DiscountType discountType);
    
    @Query("SELECT c FROM Coupon c WHERE c.isActive = true AND (c.validFrom IS NULL OR c.validFrom <= :now) AND (c.validUntil IS NULL OR c.validUntil >= :now)")
    List<Coupon> findValidCoupons(@Param("now") LocalDateTime now);
    
    @Query("SELECT c FROM Coupon c WHERE c.applicableCategory = :category AND c.isActive = true")
    List<Coupon> findByCategory(@Param("category") String category);
    
    @Query("SELECT c FROM Coupon c WHERE c.validUntil < :now AND c.isActive = true")
    List<Coupon> findExpiredCoupons(@Param("now") LocalDateTime now);
}
