package com.shopmanagement.service;

import com.shopmanagement.dto.PurchaseOrderDTO;
import com.shopmanagement.dto.PurchaseOrderDTO.PurchaseOrderItemDTO;
import com.shopmanagement.entity.*;
import com.shopmanagement.entity.PurchaseOrder.OrderStatus;
import com.shopmanagement.exception.ResourceNotFoundException;
import com.shopmanagement.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository itemRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final EmployeeRepository employeeRepository;

    public List<PurchaseOrderDTO> getAllOrders() {
        return purchaseOrderRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public PurchaseOrderDTO getOrderById(Long id) {
        PurchaseOrder order = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));
        return convertToDTO(order);
    }

    public PurchaseOrderDTO getOrderByNumber(String orderNumber) {
        PurchaseOrder order = purchaseOrderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with number: " + orderNumber));
        return convertToDTO(order);
    }

    public PurchaseOrderDTO createOrder(PurchaseOrderDTO dto) {
        log.info("Creating new purchase order for supplier id: {}", dto.getSupplierId());
        
        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + dto.getSupplierId()));
        
        PurchaseOrder order = new PurchaseOrder();
        order.setOrderNumber("PO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setSupplier(supplier);
        order.setStatus(OrderStatus.DRAFT);
        order.setExpectedDeliveryDate(dto.getExpectedDeliveryDate());
        order.setNotes(dto.getNotes());
        
        if (dto.getCreatedById() != null) {
            Employee employee = employeeRepository.findById(dto.getCreatedById())
                    .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + dto.getCreatedById()));
            order.setCreatedBy(employee);
        }
        
        PurchaseOrder savedOrder = purchaseOrderRepository.save(order);
        
        // Process items
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<PurchaseOrderItem> items = new ArrayList<>();
        
        for (PurchaseOrderItemDTO itemDTO : dto.getItems()) {
            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + itemDTO.getProductId()));
            
            PurchaseOrderItem item = new PurchaseOrderItem();
            item.setPurchaseOrder(savedOrder);
            item.setProduct(product);
            item.setQuantity(itemDTO.getQuantity());
            item.setUnitPrice(itemDTO.getUnitPrice());
            item.setTotalPrice(itemDTO.getUnitPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
            item.setReceivedQuantity(0);
            
            totalAmount = totalAmount.add(item.getTotalPrice());
            items.add(item);
        }
        
        itemRepository.saveAll(items);
        savedOrder.setItems(items);
        savedOrder.setTotalAmount(totalAmount);
        
        PurchaseOrder finalOrder = purchaseOrderRepository.save(savedOrder);
        log.info("Created purchase order with number: {}", finalOrder.getOrderNumber());
        
        return convertToDTO(finalOrder);
    }

    public PurchaseOrderDTO updateOrder(Long id, PurchaseOrderDTO dto) {
        log.info("Updating purchase order with id: {}", id);
        
        PurchaseOrder existingOrder = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));
        
        if (existingOrder.getStatus() != OrderStatus.DRAFT) {
            throw new IllegalArgumentException("Only draft orders can be updated");
        }
        
        existingOrder.setExpectedDeliveryDate(dto.getExpectedDeliveryDate());
        existingOrder.setNotes(dto.getNotes());
        
        PurchaseOrder savedOrder = purchaseOrderRepository.save(existingOrder);
        log.info("Updated purchase order with id: {}", savedOrder.getId());
        
        return convertToDTO(savedOrder);
    }

    public PurchaseOrderDTO submitOrder(Long id) {
        log.info("Submitting purchase order with id: {}", id);
        
        PurchaseOrder order = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));
        
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new IllegalArgumentException("Only draft orders can be submitted");
        }
        
        order.setStatus(OrderStatus.SUBMITTED);
        order.setOrderDate(LocalDateTime.now());
        
        PurchaseOrder savedOrder = purchaseOrderRepository.save(order);
        return convertToDTO(savedOrder);
    }

    public PurchaseOrderDTO approveOrder(Long id) {
        log.info("Approving purchase order with id: {}", id);
        
        PurchaseOrder order = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));
        
        if (order.getStatus() != OrderStatus.SUBMITTED) {
            throw new IllegalArgumentException("Only submitted orders can be approved");
        }
        
        order.setStatus(OrderStatus.APPROVED);
        
        PurchaseOrder savedOrder = purchaseOrderRepository.save(order);
        return convertToDTO(savedOrder);
    }

    public PurchaseOrderDTO markAsOrdered(Long id) {
        log.info("Marking purchase order as ordered with id: {}", id);
        
        PurchaseOrder order = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));
        
        if (order.getStatus() != OrderStatus.APPROVED) {
            throw new IllegalArgumentException("Only approved orders can be marked as ordered");
        }
        
        order.setStatus(OrderStatus.ORDERED);
        
        PurchaseOrder savedOrder = purchaseOrderRepository.save(order);
        return convertToDTO(savedOrder);
    }

    public PurchaseOrderDTO markAsShipped(Long id) {
        log.info("Marking purchase order as shipped with id: {}", id);
        
        PurchaseOrder order = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));
        
        if (order.getStatus() != OrderStatus.ORDERED) {
            throw new IllegalArgumentException("Only ordered items can be marked as shipped");
        }
        
        order.setStatus(OrderStatus.SHIPPED);
        
        PurchaseOrder savedOrder = purchaseOrderRepository.save(order);
        return convertToDTO(savedOrder);
    }

    public PurchaseOrderDTO markAsDelivered(Long id) {
        log.info("Marking purchase order as delivered with id: {}", id);
        
        PurchaseOrder order = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));
        
        if (order.getStatus() != OrderStatus.SHIPPED) {
            throw new IllegalArgumentException("Only shipped orders can be marked as delivered");
        }
        
        order.setStatus(OrderStatus.DELIVERED);
        order.setActualDeliveryDate(LocalDateTime.now());
        
        // Update product stock
        for (PurchaseOrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setQuantity(product.getQuantity() + item.getQuantity());
            productRepository.save(product);
            item.setReceivedQuantity(item.getQuantity());
        }
        itemRepository.saveAll(order.getItems());
        
        PurchaseOrder savedOrder = purchaseOrderRepository.save(order);
        return convertToDTO(savedOrder);
    }

    public PurchaseOrderDTO cancelOrder(Long id) {
        log.info("Cancelling purchase order with id: {}", id);
        
        PurchaseOrder order = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));
        
        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalArgumentException("Delivered orders cannot be cancelled");
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        
        PurchaseOrder savedOrder = purchaseOrderRepository.save(order);
        return convertToDTO(savedOrder);
    }

    public void deleteOrder(Long id) {
        log.info("Deleting purchase order with id: {}", id);
        
        PurchaseOrder order = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));
        
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new IllegalArgumentException("Only draft orders can be deleted");
        }
        
        purchaseOrderRepository.delete(order);
        log.info("Deleted purchase order with id: {}", id);
    }

    public List<PurchaseOrderDTO> getOrdersBySupplier(Long supplierId) {
        return purchaseOrderRepository.findBySupplierId(supplierId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<PurchaseOrderDTO> getOrdersByStatus(OrderStatus status) {
        return purchaseOrderRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<PurchaseOrderDTO> getOverdueOrders() {
        return purchaseOrderRepository.findOverdueOrders(LocalDateTime.now()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private PurchaseOrderDTO convertToDTO(PurchaseOrder order) {
        List<PurchaseOrderItemDTO> itemDTOs = order.getItems() != null ?
                order.getItems().stream()
                        .map(item -> PurchaseOrderItemDTO.builder()
                                .id(item.getId())
                                .productId(item.getProduct().getId())
                                .productName(item.getProduct().getName())
                                .productSku(item.getProduct().getSku())
                                .quantity(item.getQuantity())
                                .unitPrice(item.getUnitPrice())
                                .totalPrice(item.getTotalPrice())
                                .receivedQuantity(item.getReceivedQuantity())
                                .build())
                        .collect(Collectors.toList()) : new ArrayList<>();
        
        return PurchaseOrderDTO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .supplierId(order.getSupplier().getId())
                .supplierName(order.getSupplier().getName())
                .items(itemDTOs)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .orderDate(order.getOrderDate())
                .expectedDeliveryDate(order.getExpectedDeliveryDate())
                .actualDeliveryDate(order.getActualDeliveryDate())
                .notes(order.getNotes())
                .createdById(order.getCreatedBy() != null ? order.getCreatedBy().getId() : null)
                .createdByName(order.getCreatedBy() != null ? order.getCreatedBy().getFullName() : null)
                .build();
    }
}
