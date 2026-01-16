package com.shopmanagement.controller;

import com.shopmanagement.dto.StockAlertDTO;
import com.shopmanagement.entity.StockAlert.AlertType;
import com.shopmanagement.service.StockAlertService;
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
@RequestMapping("/v1/stock-alerts")
@RequiredArgsConstructor
@Tag(name = "Stock Alert Thresholds", description = "Stock alert threshold management APIs")
public class StockAlertController {

    private final StockAlertService stockAlertService;

    @GetMapping
    @Operation(summary = "Get all stock alerts", description = "Retrieve a list of all stock alerts")
    public ResponseEntity<List<StockAlertDTO>> getAllAlerts() {
        return ResponseEntity.ok(stockAlertService.getAllAlerts());
    }

    @GetMapping("/active")
    @Operation(summary = "Get active stock alerts", description = "Retrieve a list of all active stock alerts")
    public ResponseEntity<List<StockAlertDTO>> getActiveAlerts() {
        return ResponseEntity.ok(stockAlertService.getActiveAlerts());
    }

    @GetMapping("/unacknowledged")
    @Operation(summary = "Get unacknowledged alerts", description = "Retrieve unacknowledged active alerts")
    public ResponseEntity<List<StockAlertDTO>> getUnacknowledgedAlerts() {
        return ResponseEntity.ok(stockAlertService.getUnacknowledgedAlerts());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get stock alert by ID", description = "Retrieve a stock alert by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Alert found"),
            @ApiResponse(responseCode = "404", description = "Alert not found")
    })
    public ResponseEntity<StockAlertDTO> getAlertById(
            @Parameter(description = "Alert ID") @PathVariable Long id) {
        return ResponseEntity.ok(stockAlertService.getAlertById(id));
    }

    @PostMapping
    @Operation(summary = "Create a stock alert", description = "Create a new stock alert")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Alert created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<StockAlertDTO> createAlert(@Valid @RequestBody StockAlertDTO alertDTO) {
        StockAlertDTO createdAlert = stockAlertService.createAlert(alertDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAlert);
    }

    @PostMapping("/{id}/acknowledge")
    @Operation(summary = "Acknowledge an alert", description = "Acknowledge a stock alert")
    public ResponseEntity<StockAlertDTO> acknowledgeAlert(
            @Parameter(description = "Alert ID") @PathVariable Long id,
            @Parameter(description = "Employee ID") @RequestParam Long employeeId) {
        return ResponseEntity.ok(stockAlertService.acknowledgeAlert(id, employeeId));
    }

    @PostMapping("/{id}/resolve")
    @Operation(summary = "Resolve an alert", description = "Mark a stock alert as resolved")
    public ResponseEntity<StockAlertDTO> resolveAlert(
            @Parameter(description = "Alert ID") @PathVariable Long id) {
        return ResponseEntity.ok(stockAlertService.resolveAlert(id));
    }

    @PostMapping("/{id}/dismiss")
    @Operation(summary = "Dismiss an alert", description = "Dismiss a stock alert")
    public ResponseEntity<StockAlertDTO> dismissAlert(
            @Parameter(description = "Alert ID") @PathVariable Long id) {
        return ResponseEntity.ok(stockAlertService.dismissAlert(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an alert", description = "Delete a stock alert")
    public ResponseEntity<Void> deleteAlert(
            @Parameter(description = "Alert ID") @PathVariable Long id) {
        stockAlertService.deleteAlert(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get alerts by product", description = "Retrieve alerts for a specific product")
    public ResponseEntity<List<StockAlertDTO>> getAlertsByProduct(
            @Parameter(description = "Product ID") @PathVariable Long productId) {
        return ResponseEntity.ok(stockAlertService.getAlertsByProduct(productId));
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Get alerts by type", description = "Retrieve alerts by alert type")
    public ResponseEntity<List<StockAlertDTO>> getAlertsByType(
            @Parameter(description = "Alert type") @PathVariable AlertType type) {
        return ResponseEntity.ok(stockAlertService.getAlertsByType(type));
    }

    @GetMapping("/count")
    @Operation(summary = "Get active alert count", description = "Get the count of active alerts")
    public ResponseEntity<Long> countActiveAlerts() {
        return ResponseEntity.ok(stockAlertService.countActiveAlerts());
    }

    @PostMapping("/check")
    @Operation(summary = "Run stock alert check", description = "Manually trigger stock alert check")
    public ResponseEntity<Void> checkAndCreateAlerts() {
        stockAlertService.checkAndCreateAlerts();
        return ResponseEntity.ok().build();
    }
}
