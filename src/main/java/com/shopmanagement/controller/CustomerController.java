package com.shopmanagement.controller;

import com.shopmanagement.dto.CustomerDTO;
import com.shopmanagement.entity.Customer.LoyaltyTier;
import com.shopmanagement.service.CustomerService;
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
@RequestMapping("/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customer Profile & Loyalty", description = "Customer profile and loyalty points management APIs")
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    @Operation(summary = "Get all customers", description = "Retrieve a list of all customers")
    public ResponseEntity<List<CustomerDTO>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/active")
    @Operation(summary = "Get active customers", description = "Retrieve a list of all active customers")
    public ResponseEntity<List<CustomerDTO>> getActiveCustomers() {
        return ResponseEntity.ok(customerService.getActiveCustomers());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID", description = "Retrieve a customer by their ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customer found"),
            @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    public ResponseEntity<CustomerDTO> getCustomerById(
            @Parameter(description = "Customer ID") @PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get customer by code", description = "Retrieve a customer by their code")
    public ResponseEntity<CustomerDTO> getCustomerByCode(
            @Parameter(description = "Customer code") @PathVariable String code) {
        return ResponseEntity.ok(customerService.getCustomerByCode(code));
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get customer by email", description = "Retrieve a customer by their email")
    public ResponseEntity<CustomerDTO> getCustomerByEmail(
            @Parameter(description = "Customer email") @PathVariable String email) {
        return ResponseEntity.ok(customerService.getCustomerByEmail(email));
    }

    @PostMapping
    @Operation(summary = "Create a new customer", description = "Register a new customer")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Customer created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<CustomerDTO> createCustomer(@Valid @RequestBody CustomerDTO customerDTO) {
        CustomerDTO createdCustomer = customerService.createCustomer(customerDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCustomer);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a customer", description = "Update an existing customer")
    public ResponseEntity<CustomerDTO> updateCustomer(
            @Parameter(description = "Customer ID") @PathVariable Long id,
            @Valid @RequestBody CustomerDTO customerDTO) {
        return ResponseEntity.ok(customerService.updateCustomer(id, customerDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a customer", description = "Deactivate a customer")
    public ResponseEntity<Void> deleteCustomer(
            @Parameter(description = "Customer ID") @PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/loyalty/add")
    @Operation(summary = "Add loyalty points", description = "Add loyalty points to a customer")
    public ResponseEntity<CustomerDTO> addLoyaltyPoints(
            @Parameter(description = "Customer ID") @PathVariable Long id,
            @Parameter(description = "Points to add") @RequestParam Integer points) {
        return ResponseEntity.ok(customerService.addLoyaltyPoints(id, points));
    }

    @PostMapping("/{id}/loyalty/deduct")
    @Operation(summary = "Deduct loyalty points", description = "Deduct loyalty points from a customer")
    public ResponseEntity<CustomerDTO> deductLoyaltyPoints(
            @Parameter(description = "Customer ID") @PathVariable Long id,
            @Parameter(description = "Points to deduct") @RequestParam Integer points) {
        return ResponseEntity.ok(customerService.deductLoyaltyPoints(id, points));
    }

    @GetMapping("/loyalty/{tier}")
    @Operation(summary = "Get customers by loyalty tier", description = "Retrieve customers by loyalty tier")
    public ResponseEntity<List<CustomerDTO>> getCustomersByLoyaltyTier(
            @Parameter(description = "Loyalty tier") @PathVariable LoyaltyTier tier) {
        return ResponseEntity.ok(customerService.getCustomersByLoyaltyTier(tier));
    }

    @GetMapping("/search")
    @Operation(summary = "Search customers", description = "Search customers by name")
    public ResponseEntity<List<CustomerDTO>> searchCustomers(
            @Parameter(description = "Search term") @RequestParam String q) {
        return ResponseEntity.ok(customerService.searchCustomers(q));
    }
}
