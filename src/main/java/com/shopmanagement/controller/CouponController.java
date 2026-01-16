package com.shopmanagement.controller;

import com.shopmanagement.dto.CouponDTO;
import com.shopmanagement.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/v1/coupons")
@RequiredArgsConstructor
@Tag(name = "Discount/Coupon Application", description = "Discount and coupon management APIs")
public class CouponController {

    private final CouponService couponService;

    @GetMapping
    @Operation(summary = "Get all coupons", description = "Retrieve a list of all coupons")
    public ResponseEntity<List<CouponDTO>> getAllCoupons() {
        return ResponseEntity.ok(couponService.getAllCoupons());
    }

    @GetMapping("/active")
    @Operation(summary = "Get active coupons", description = "Retrieve a list of all active coupons")
    public ResponseEntity<List<CouponDTO>> getActiveCoupons() {
        return ResponseEntity.ok(couponService.getActiveCoupons());
    }

    @GetMapping("/valid")
    @Operation(summary = "Get valid coupons", description = "Retrieve a list of currently valid coupons")
    public ResponseEntity<List<CouponDTO>> getValidCoupons() {
        return ResponseEntity.ok(couponService.getValidCoupons());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get coupon by ID", description = "Retrieve a coupon by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Coupon found"),
            @ApiResponse(responseCode = "404", description = "Coupon not found")
    })
    public ResponseEntity<CouponDTO> getCouponById(
            @Parameter(description = "Coupon ID") @PathVariable Long id) {
        return ResponseEntity.ok(couponService.getCouponById(id));
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get coupon by code", description = "Retrieve a coupon by its code")
    public ResponseEntity<CouponDTO> getCouponByCode(
            @Parameter(description = "Coupon code") @PathVariable String code) {
        return ResponseEntity.ok(couponService.getCouponByCode(code));
    }

    @PostMapping
    @Operation(summary = "Create a new coupon", description = "Create a new discount coupon")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Coupon created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<CouponDTO> createCoupon(@Valid @RequestBody CouponDTO couponDTO) {
        CouponDTO createdCoupon = couponService.createCoupon(couponDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCoupon);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a coupon", description = "Update an existing coupon")
    public ResponseEntity<CouponDTO> updateCoupon(
            @Parameter(description = "Coupon ID") @PathVariable Long id,
            @Valid @RequestBody CouponDTO couponDTO) {
        return ResponseEntity.ok(couponService.updateCoupon(id, couponDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a coupon", description = "Delete a coupon")
    public ResponseEntity<Void> deleteCoupon(
            @Parameter(description = "Coupon ID") @PathVariable Long id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate a coupon", description = "Deactivate a coupon")
    public ResponseEntity<CouponDTO> deactivateCoupon(
            @Parameter(description = "Coupon ID") @PathVariable Long id) {
        return ResponseEntity.ok(couponService.deactivateCoupon(id));
    }

    @PostMapping("/validate")
    @Operation(summary = "Validate a coupon", description = "Validate and get coupon details for an order")
    public ResponseEntity<CouponDTO> validateCoupon(
            @Parameter(description = "Coupon code") @RequestParam String code,
            @Parameter(description = "Order total") @RequestParam BigDecimal orderTotal) {
        return ResponseEntity.ok(couponService.validateAndApplyCoupon(code, orderTotal));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Get coupons by category", description = "Retrieve coupons by applicable category")
    public ResponseEntity<List<CouponDTO>> getCouponsByCategory(
            @Parameter(description = "Category name") @PathVariable String category) {
        return ResponseEntity.ok(couponService.getCouponsByCategory(category));
    }
}
