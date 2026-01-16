package com.shopmanagement.service;

import com.shopmanagement.dto.CouponDTO;
import com.shopmanagement.entity.Coupon;
import com.shopmanagement.exception.ResourceNotFoundException;
import com.shopmanagement.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CouponService {

    private final CouponRepository couponRepository;

    public List<CouponDTO> getAllCoupons() {
        return couponRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CouponDTO> getActiveCoupons() {
        return couponRepository.findByIsActiveTrue().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CouponDTO> getValidCoupons() {
        return couponRepository.findValidCoupons(LocalDateTime.now()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CouponDTO getCouponById(Long id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));
        return convertToDTO(coupon);
    }

    public CouponDTO getCouponByCode(String code) {
        Coupon coupon = couponRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with code: " + code));
        return convertToDTO(coupon);
    }

    public CouponDTO createCoupon(CouponDTO dto) {
        log.info("Creating new coupon with code: {}", dto.getCode());
        
        if (couponRepository.findByCode(dto.getCode()).isPresent()) {
            throw new IllegalArgumentException("Coupon with code " + dto.getCode() + " already exists");
        }
        
        Coupon coupon = convertToEntity(dto);
        coupon.setTimesUsed(0);
        coupon.setIsActive(true);
        
        Coupon savedCoupon = couponRepository.save(coupon);
        log.info("Created coupon with id: {}", savedCoupon.getId());
        
        return convertToDTO(savedCoupon);
    }

    public CouponDTO updateCoupon(Long id, CouponDTO dto) {
        log.info("Updating coupon with id: {}", id);
        
        Coupon existingCoupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));
        
        existingCoupon.setDescription(dto.getDescription());
        existingCoupon.setDiscountType(dto.getDiscountType());
        existingCoupon.setDiscountValue(dto.getDiscountValue());
        existingCoupon.setMinPurchaseAmount(dto.getMinPurchaseAmount());
        existingCoupon.setMaxDiscountAmount(dto.getMaxDiscountAmount());
        existingCoupon.setValidFrom(dto.getValidFrom());
        existingCoupon.setValidUntil(dto.getValidUntil());
        existingCoupon.setUsageLimit(dto.getUsageLimit());
        existingCoupon.setApplicableCategory(dto.getApplicableCategory());
        
        if (dto.getIsActive() != null) {
            existingCoupon.setIsActive(dto.getIsActive());
        }
        
        Coupon savedCoupon = couponRepository.save(existingCoupon);
        log.info("Updated coupon with id: {}", savedCoupon.getId());
        
        return convertToDTO(savedCoupon);
    }

    public CouponDTO deactivateCoupon(Long id) {
        log.info("Deactivating coupon with id: {}", id);
        
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));
        
        coupon.setIsActive(false);
        Coupon savedCoupon = couponRepository.save(coupon);
        
        return convertToDTO(savedCoupon);
    }

    public void deleteCoupon(Long id) {
        log.info("Deleting coupon with id: {}", id);
        
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));
        
        couponRepository.delete(coupon);
        log.info("Deleted coupon with id: {}", id);
    }

    public CouponDTO validateAndApplyCoupon(String code, BigDecimal orderTotal) {
        log.info("Validating coupon: {} for order total: {}", code, orderTotal);
        
        Coupon coupon = couponRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found: " + code));
        
        if (!coupon.isValid()) {
            throw new IllegalArgumentException("Coupon is not valid or has expired");
        }
        
        if (coupon.getMinPurchaseAmount() != null && orderTotal.compareTo(coupon.getMinPurchaseAmount()) < 0) {
            throw new IllegalArgumentException("Order total does not meet minimum purchase requirement");
        }
        
        return convertToDTO(coupon);
    }

    public List<CouponDTO> getCouponsByCategory(String category) {
        return couponRepository.findByCategory(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private CouponDTO convertToDTO(Coupon coupon) {
        return CouponDTO.builder()
                .id(coupon.getId())
                .code(coupon.getCode())
                .description(coupon.getDescription())
                .discountType(coupon.getDiscountType())
                .discountValue(coupon.getDiscountValue())
                .minPurchaseAmount(coupon.getMinPurchaseAmount())
                .maxDiscountAmount(coupon.getMaxDiscountAmount())
                .validFrom(coupon.getValidFrom())
                .validUntil(coupon.getValidUntil())
                .usageLimit(coupon.getUsageLimit())
                .timesUsed(coupon.getTimesUsed())
                .isActive(coupon.getIsActive())
                .applicableCategory(coupon.getApplicableCategory())
                .build();
    }

    private Coupon convertToEntity(CouponDTO dto) {
        return Coupon.builder()
                .code(dto.getCode())
                .description(dto.getDescription())
                .discountType(dto.getDiscountType())
                .discountValue(dto.getDiscountValue())
                .minPurchaseAmount(dto.getMinPurchaseAmount())
                .maxDiscountAmount(dto.getMaxDiscountAmount())
                .validFrom(dto.getValidFrom())
                .validUntil(dto.getValidUntil())
                .usageLimit(dto.getUsageLimit())
                .applicableCategory(dto.getApplicableCategory())
                .build();
    }
}
