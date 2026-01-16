package com.shopmanagement.controller;

import com.shopmanagement.dto.SupplierDTO;
import com.shopmanagement.entity.Supplier.SupplierStatus;
import com.shopmanagement.service.SupplierService;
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

import java.util.List;

@RestController
@RequestMapping("/v1/suppliers")
@RequiredArgsConstructor
@Tag(name = "Supplier Onboarding", description = "Supplier onboarding and management APIs")
public class SupplierController {

    private final SupplierService supplierService;

    @GetMapping
    @Operation(summary = "Get all suppliers", description = "Retrieve a list of all suppliers")
    public ResponseEntity<List<SupplierDTO>> getAllSuppliers() {
        return ResponseEntity.ok(supplierService.getAllSuppliers());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get supplier by ID", description = "Retrieve a supplier by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Supplier found"),
            @ApiResponse(responseCode = "404", description = "Supplier not found")
    })
    public ResponseEntity<SupplierDTO> getSupplierById(
            @Parameter(description = "Supplier ID") @PathVariable Long id) {
        return ResponseEntity.ok(supplierService.getSupplierById(id));
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get supplier by code", description = "Retrieve a supplier by its code")
    public ResponseEntity<SupplierDTO> getSupplierByCode(
            @Parameter(description = "Supplier code") @PathVariable String code) {
        return ResponseEntity.ok(supplierService.getSupplierByCode(code));
    }

    @PostMapping
    @Operation(summary = "Create a new supplier", description = "Onboard a new supplier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Supplier created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<SupplierDTO> createSupplier(@Valid @RequestBody SupplierDTO supplierDTO) {
        SupplierDTO createdSupplier = supplierService.createSupplier(supplierDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdSupplier);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a supplier", description = "Update an existing supplier")
    public ResponseEntity<SupplierDTO> updateSupplier(
            @Parameter(description = "Supplier ID") @PathVariable Long id,
            @Valid @RequestBody SupplierDTO supplierDTO) {
        return ResponseEntity.ok(supplierService.updateSupplier(id, supplierDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a supplier", description = "Delete a supplier")
    public ResponseEntity<Void> deleteSupplier(
            @Parameter(description = "Supplier ID") @PathVariable Long id) {
        supplierService.deleteSupplier(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve a supplier", description = "Approve a pending supplier")
    public ResponseEntity<SupplierDTO> approveSupplier(
            @Parameter(description = "Supplier ID") @PathVariable Long id) {
        return ResponseEntity.ok(supplierService.approveSupplier(id));
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject a supplier", description = "Reject a pending supplier")
    public ResponseEntity<SupplierDTO> rejectSupplier(
            @Parameter(description = "Supplier ID") @PathVariable Long id) {
        return ResponseEntity.ok(supplierService.rejectSupplier(id));
    }

    @PostMapping("/{id}/suspend")
    @Operation(summary = "Suspend a supplier", description = "Suspend an active supplier")
    public ResponseEntity<SupplierDTO> suspendSupplier(
            @Parameter(description = "Supplier ID") @PathVariable Long id) {
        return ResponseEntity.ok(supplierService.suspendSupplier(id));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get suppliers by status", description = "Retrieve suppliers by status")
    public ResponseEntity<List<SupplierDTO>> getSuppliersByStatus(
            @Parameter(description = "Supplier status") @PathVariable SupplierStatus status) {
        return ResponseEntity.ok(supplierService.getSuppliersByStatus(status));
    }

    @GetMapping("/search")
    @Operation(summary = "Search suppliers", description = "Search suppliers by name")
    public ResponseEntity<List<SupplierDTO>> searchSuppliers(
            @Parameter(description = "Search term") @RequestParam String q) {
        return ResponseEntity.ok(supplierService.searchSuppliers(q));
    }
}
