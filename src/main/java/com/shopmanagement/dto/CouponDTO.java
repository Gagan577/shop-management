package com.shopmanagement.dto;

import com.shopmanagement.entity.Coupon.DiscountType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CouponDTO {
    
    private Long id;
    
    @NotBlank(message = "Coupon code is required")
    @Size(max = 50, message = "Code must not exceed 50 characters")
    private String code;
    
    @Size(max = 200, message = "Description must not exceed 200 characters")
    private String description;
    
    @NotNull(message = "Discount type is required")
    private DiscountType discountType;
    
    @NotNull(message = "Discount value is required")
    @DecimalMin(value = "0.01", message = "Discount value must be greater than 0")
    private BigDecimal discountValue;
    
    @DecimalMin(value = "0", message = "Minimum purchase amount cannot be negative")
    private BigDecimal minPurchaseAmount;
    
    @DecimalMin(value = "0", message = "Maximum discount amount cannot be negative")
    private BigDecimal maxDiscountAmount;
    
    private LocalDateTime validFrom;
    private LocalDateTime validUntil;
    
    @Min(value = 1, message = "Usage limit must be at least 1")
    private Integer usageLimit;
    
    private Integer timesUsed;
    
    private Boolean isActive;
    
    @Size(max = 100, message = "Category must not exceed 100 characters")
    private String applicableCategory;
}
