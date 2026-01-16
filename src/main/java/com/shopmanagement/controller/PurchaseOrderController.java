package com.shopmanagement.controller;

import com.shopmanagement.dto.PurchaseOrderDTO;
import com.shopmanagement.entity.PurchaseOrder.OrderStatus;
import com.shopmanagement.service.PurchaseOrderService;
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
@RequestMapping("/v1/purchase-orders")
@RequiredArgsConstructor
@Tag(name = "Purchase Order Generation", description = "Purchase order generation and management APIs")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @GetMapping
    @Operation(summary = "Get all purchase orders", description = "Retrieve a list of all purchase orders")
    public ResponseEntity<List<PurchaseOrderDTO>> getAllOrders() {
        return ResponseEntity.ok(purchaseOrderService.getAllOrders());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get purchase order by ID", description = "Retrieve a purchase order by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order found"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<PurchaseOrderDTO> getOrderById(
            @Parameter(description = "Order ID") @PathVariable Long id) {
        return ResponseEntity.ok(purchaseOrderService.getOrderById(id));
    }

    @GetMapping("/number/{orderNumber}")
    @Operation(summary = "Get purchase order by number", description = "Retrieve a purchase order by its number")
    public ResponseEntity<PurchaseOrderDTO> getOrderByNumber(
            @Parameter(description = "Order number") @PathVariable String orderNumber) {
        return ResponseEntity.ok(purchaseOrderService.getOrderByNumber(orderNumber));
    }

    @PostMapping
    @Operation(summary = "Create a purchase order", description = "Create a new purchase order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<PurchaseOrderDTO> createOrder(@Valid @RequestBody PurchaseOrderDTO orderDTO) {
        PurchaseOrderDTO createdOrder = purchaseOrderService.createOrder(orderDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a purchase order", description = "Update a draft purchase order")
    public ResponseEntity<PurchaseOrderDTO> updateOrder(
            @Parameter(description = "Order ID") @PathVariable Long id,
            @Valid @RequestBody PurchaseOrderDTO orderDTO) {
        return ResponseEntity.ok(purchaseOrderService.updateOrder(id, orderDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a purchase order", description = "Delete a draft purchase order")
    public ResponseEntity<Void> deleteOrder(
            @Parameter(description = "Order ID") @PathVariable Long id) {
        purchaseOrderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "Submit a purchase order", description = "Submit a draft order for approval")
    public ResponseEntity<PurchaseOrderDTO> submitOrder(
            @Parameter(description = "Order ID") @PathVariable Long id) {
        return ResponseEntity.ok(purchaseOrderService.submitOrder(id));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve a purchase order", description = "Approve a submitted order")
    public ResponseEntity<PurchaseOrderDTO> approveOrder(
            @Parameter(description = "Order ID") @PathVariable Long id) {
        return ResponseEntity.ok(purchaseOrderService.approveOrder(id));
    }

    @PostMapping("/{id}/mark-ordered")
    @Operation(summary = "Mark as ordered", description = "Mark an approved order as ordered")
    public ResponseEntity<PurchaseOrderDTO> markAsOrdered(
            @Parameter(description = "Order ID") @PathVariable Long id) {
        return ResponseEntity.ok(purchaseOrderService.markAsOrdered(id));
    }

    @PostMapping("/{id}/mark-shipped")
    @Operation(summary = "Mark as shipped", description = "Mark an order as shipped")
    public ResponseEntity<PurchaseOrderDTO> markAsShipped(
            @Parameter(description = "Order ID") @PathVariable Long id) {
        return ResponseEntity.ok(purchaseOrderService.markAsShipped(id));
    }

    @PostMapping("/{id}/mark-delivered")
    @Operation(summary = "Mark as delivered", description = "Mark an order as delivered and update stock")
    public ResponseEntity<PurchaseOrderDTO> markAsDelivered(
            @Parameter(description = "Order ID") @PathVariable Long id) {
        return ResponseEntity.ok(purchaseOrderService.markAsDelivered(id));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel a purchase order", description = "Cancel a purchase order")
    public ResponseEntity<PurchaseOrderDTO> cancelOrder(
            @Parameter(description = "Order ID") @PathVariable Long id) {
        return ResponseEntity.ok(purchaseOrderService.cancelOrder(id));
    }

    @GetMapping("/supplier/{supplierId}")
    @Operation(summary = "Get orders by supplier", description = "Retrieve orders for a specific supplier")
    public ResponseEntity<List<PurchaseOrderDTO>> getOrdersBySupplier(
            @Parameter(description = "Supplier ID") @PathVariable Long supplierId) {
        return ResponseEntity.ok(purchaseOrderService.getOrdersBySupplier(supplierId));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get orders by status", description = "Retrieve orders by status")
    public ResponseEntity<List<PurchaseOrderDTO>> getOrdersByStatus(
            @Parameter(description = "Order status") @PathVariable OrderStatus status) {
        return ResponseEntity.ok(purchaseOrderService.getOrdersByStatus(status));
    }

    @GetMapping("/overdue")
    @Operation(summary = "Get overdue orders", description = "Retrieve overdue purchase orders")
    public ResponseEntity<List<PurchaseOrderDTO>> getOverdueOrders() {
        return ResponseEntity.ok(purchaseOrderService.getOverdueOrders());
    }
}
