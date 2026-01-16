package com.shopmanagement.service;

import com.shopmanagement.dto.SalesTransactionDTO;
import com.shopmanagement.dto.SalesTransactionDTO.TransactionItemDTO;
import com.shopmanagement.entity.*;
import com.shopmanagement.exception.ResourceNotFoundException;
import com.shopmanagement.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SalesTransactionService {

    private final SalesTransactionRepository transactionRepository;
    private final TransactionItemRepository itemRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final CouponRepository couponRepository;

    private static final BigDecimal TAX_RATE = new BigDecimal("0.10"); // 10% tax
    private static final int LOYALTY_POINTS_PER_DOLLAR = 10;

    public List<SalesTransactionDTO> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public SalesTransactionDTO getTransactionById(Long id) {
        SalesTransaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
        return convertToDTO(transaction);
    }

    public SalesTransactionDTO getTransactionByNumber(String transactionNumber) {
        SalesTransaction transaction = transactionRepository.findByTransactionNumber(transactionNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with number: " + transactionNumber));
        return convertToDTO(transaction);
    }

    public SalesTransactionDTO createTransaction(SalesTransactionDTO dto) {
        log.info("Creating new sales transaction");
        
        SalesTransaction transaction = new SalesTransaction();
        transaction.setTransactionNumber("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        transaction.setPaymentMethod(dto.getPaymentMethod());
        transaction.setStatus(SalesTransaction.TransactionStatus.PENDING);
        
        // Set customer if provided
        if (dto.getCustomerId() != null) {
            Customer customer = customerRepository.findById(dto.getCustomerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + dto.getCustomerId()));
            transaction.setCustomer(customer);
        }
        
        // Set employee if provided
        if (dto.getEmployeeId() != null) {
            Employee employee = employeeRepository.findById(dto.getEmployeeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + dto.getEmployeeId()));
            transaction.setEmployee(employee);
        }
        
        // Save transaction first to get ID
        SalesTransaction savedTransaction = transactionRepository.save(transaction);
        
        // Process items
        BigDecimal subtotal = BigDecimal.ZERO;
        List<TransactionItem> items = new ArrayList<>();
        
        for (TransactionItemDTO itemDTO : dto.getItems()) {
            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + itemDTO.getProductId()));
            
            // Check stock
            if (product.getQuantity() < itemDTO.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
            }
            
            TransactionItem item = new TransactionItem();
            item.setTransaction(savedTransaction);
            item.setProduct(product);
            item.setQuantity(itemDTO.getQuantity());
            item.setUnitPrice(product.getPrice());
            item.setDiscountAmount(BigDecimal.ZERO);
            item.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
            
            subtotal = subtotal.add(item.getTotalPrice());
            items.add(item);
            
            // Update product stock
            product.setQuantity(product.getQuantity() - itemDTO.getQuantity());
            productRepository.save(product);
        }
        
        itemRepository.saveAll(items);
        savedTransaction.setItems(items);
        
        // Calculate totals
        savedTransaction.setSubtotal(subtotal);
        
        // Apply coupon if provided
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (dto.getCouponCode() != null && !dto.getCouponCode().isEmpty()) {
            Coupon coupon = couponRepository.findByCode(dto.getCouponCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Coupon not found: " + dto.getCouponCode()));
            
            if (!coupon.isValid()) {
                throw new IllegalArgumentException("Coupon is not valid or has expired");
            }
            
            discountAmount = calculateDiscount(coupon, subtotal);
            coupon.setTimesUsed(coupon.getTimesUsed() + 1);
            couponRepository.save(coupon);
            savedTransaction.setCoupon(coupon);
        }
        savedTransaction.setDiscountAmount(discountAmount);
        
        // Calculate tax
        BigDecimal taxableAmount = subtotal.subtract(discountAmount);
        BigDecimal taxAmount = taxableAmount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        savedTransaction.setTaxAmount(taxAmount);
        
        // Calculate total
        BigDecimal totalAmount = taxableAmount.add(taxAmount);
        savedTransaction.setTotalAmount(totalAmount);
        
        // Handle loyalty points
        if (dto.getLoyaltyPointsUsed() != null && dto.getLoyaltyPointsUsed() > 0 && savedTransaction.getCustomer() != null) {
            Customer customer = savedTransaction.getCustomer();
            if (customer.getLoyaltyPoints() < dto.getLoyaltyPointsUsed()) {
                throw new IllegalArgumentException("Insufficient loyalty points");
            }
            savedTransaction.setLoyaltyPointsUsed(dto.getLoyaltyPointsUsed());
        }
        
        // Calculate earned loyalty points
        int earnedPoints = totalAmount.intValue() * LOYALTY_POINTS_PER_DOLLAR;
        savedTransaction.setLoyaltyPointsEarned(earnedPoints);
        
        // Mark as completed
        savedTransaction.setStatus(SalesTransaction.TransactionStatus.COMPLETED);
        
        // Update customer loyalty points
        if (savedTransaction.getCustomer() != null) {
            Customer customer = savedTransaction.getCustomer();
            int netPoints = earnedPoints - (savedTransaction.getLoyaltyPointsUsed() != null ? savedTransaction.getLoyaltyPointsUsed() : 0);
            customer.setLoyaltyPoints(customer.getLoyaltyPoints() + netPoints);
            customerRepository.save(customer);
        }
        
        SalesTransaction finalTransaction = transactionRepository.save(savedTransaction);
        log.info("Created transaction with number: {}", finalTransaction.getTransactionNumber());
        
        return convertToDTO(finalTransaction);
    }

    public SalesTransactionDTO cancelTransaction(Long id) {
        log.info("Cancelling transaction with id: {}", id);
        
        SalesTransaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
        
        if (transaction.getStatus() != SalesTransaction.TransactionStatus.COMPLETED) {
            throw new IllegalArgumentException("Only completed transactions can be cancelled");
        }
        
        // Restore product stock
        for (TransactionItem item : transaction.getItems()) {
            Product product = item.getProduct();
            product.setQuantity(product.getQuantity() + item.getQuantity());
            productRepository.save(product);
        }
        
        // Reverse loyalty points
        if (transaction.getCustomer() != null) {
            Customer customer = transaction.getCustomer();
            int netPoints = (transaction.getLoyaltyPointsUsed() != null ? transaction.getLoyaltyPointsUsed() : 0) 
                          - transaction.getLoyaltyPointsEarned();
            customer.setLoyaltyPoints(customer.getLoyaltyPoints() + netPoints);
            customerRepository.save(customer);
        }
        
        transaction.setStatus(SalesTransaction.TransactionStatus.CANCELLED);
        SalesTransaction savedTransaction = transactionRepository.save(transaction);
        
        return convertToDTO(savedTransaction);
    }

    public List<SalesTransactionDTO> getTransactionsByCustomer(Long customerId) {
        return transactionRepository.findByCustomerId(customerId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<SalesTransactionDTO> getTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return transactionRepository.findByDateRange(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private BigDecimal calculateDiscount(Coupon coupon, BigDecimal subtotal) {
        BigDecimal discount;
        
        if (coupon.getMinPurchaseAmount() != null && subtotal.compareTo(coupon.getMinPurchaseAmount()) < 0) {
            return BigDecimal.ZERO;
        }
        
        switch (coupon.getDiscountType()) {
            case PERCENTAGE:
                discount = subtotal.multiply(coupon.getDiscountValue().divide(BigDecimal.valueOf(100)));
                break;
            case FIXED_AMOUNT:
                discount = coupon.getDiscountValue();
                break;
            default:
                discount = BigDecimal.ZERO;
        }
        
        if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
            discount = coupon.getMaxDiscountAmount();
        }
        
        return discount.setScale(2, RoundingMode.HALF_UP);
    }

    private SalesTransactionDTO convertToDTO(SalesTransaction transaction) {
        List<TransactionItemDTO> itemDTOs = transaction.getItems() != null ?
                transaction.getItems().stream()
                        .map(item -> TransactionItemDTO.builder()
                                .id(item.getId())
                                .productId(item.getProduct().getId())
                                .productName(item.getProduct().getName())
                                .productSku(item.getProduct().getSku())
                                .quantity(item.getQuantity())
                                .unitPrice(item.getUnitPrice())
                                .discountAmount(item.getDiscountAmount())
                                .totalPrice(item.getTotalPrice())
                                .build())
                        .collect(Collectors.toList()) : new ArrayList<>();
        
        return SalesTransactionDTO.builder()
                .id(transaction.getId())
                .transactionNumber(transaction.getTransactionNumber())
                .customerId(transaction.getCustomer() != null ? transaction.getCustomer().getId() : null)
                .customerName(transaction.getCustomer() != null ? transaction.getCustomer().getFullName() : null)
                .employeeId(transaction.getEmployee() != null ? transaction.getEmployee().getId() : null)
                .employeeName(transaction.getEmployee() != null ? transaction.getEmployee().getFullName() : null)
                .items(itemDTOs)
                .subtotal(transaction.getSubtotal())
                .discountAmount(transaction.getDiscountAmount())
                .taxAmount(transaction.getTaxAmount())
                .totalAmount(transaction.getTotalAmount())
                .couponId(transaction.getCoupon() != null ? transaction.getCoupon().getId() : null)
                .couponCode(transaction.getCoupon() != null ? transaction.getCoupon().getCode() : null)
                .paymentMethod(transaction.getPaymentMethod())
                .status(transaction.getStatus())
                .loyaltyPointsEarned(transaction.getLoyaltyPointsEarned())
                .loyaltyPointsUsed(transaction.getLoyaltyPointsUsed())
                .transactionDate(transaction.getTransactionDate())
                .build();
    }
}
