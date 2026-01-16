package com.shopmanagement.controller;

import com.shopmanagement.dto.SalesTransactionDTO;
import com.shopmanagement.service.SalesTransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Sales Transaction", description = "Sales transaction processing APIs")
public class SalesTransactionController {

    private final SalesTransactionService transactionService;

    @GetMapping
    @Operation(summary = "Get all transactions", description = "Retrieve a list of all sales transactions")
    public ResponseEntity<List<SalesTransactionDTO>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID", description = "Retrieve a transaction by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transaction found"),
            @ApiResponse(responseCode = "404", description = "Transaction not found")
    })
    public ResponseEntity<SalesTransactionDTO> getTransactionById(
            @Parameter(description = "Transaction ID") @PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getTransactionById(id));
    }

    @GetMapping("/number/{transactionNumber}")
    @Operation(summary = "Get transaction by number", description = "Retrieve a transaction by its number")
    public ResponseEntity<SalesTransactionDTO> getTransactionByNumber(
            @Parameter(description = "Transaction number") @PathVariable String transactionNumber) {
        return ResponseEntity.ok(transactionService.getTransactionByNumber(transactionNumber));
    }

    @PostMapping
    @Operation(summary = "Create a new transaction", description = "Process a new sales transaction")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Transaction created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<SalesTransactionDTO> createTransaction(
            @Valid @RequestBody SalesTransactionDTO transactionDTO) {
        SalesTransactionDTO createdTransaction = transactionService.createTransaction(transactionDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTransaction);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel a transaction", description = "Cancel a completed transaction")
    public ResponseEntity<SalesTransactionDTO> cancelTransaction(
            @Parameter(description = "Transaction ID") @PathVariable Long id) {
        return ResponseEntity.ok(transactionService.cancelTransaction(id));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get transactions by customer", description = "Retrieve transactions by customer ID")
    public ResponseEntity<List<SalesTransactionDTO>> getTransactionsByCustomer(
            @Parameter(description = "Customer ID") @PathVariable Long customerId) {
        return ResponseEntity.ok(transactionService.getTransactionsByCustomer(customerId));
    }

    @GetMapping("/date-range")
    @Operation(summary = "Get transactions by date range", description = "Retrieve transactions within a date range")
    public ResponseEntity<List<SalesTransactionDTO>> getTransactionsByDateRange(
            @Parameter(description = "Start date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(transactionService.getTransactionsByDateRange(startDate, endDate));
    }
}
