package com.shopmanagement.soap.endpoint;

import com.shopmanagement.entity.Product;
import com.shopmanagement.entity.Supplier;
import com.shopmanagement.repository.ProductRepository;
import com.shopmanagement.repository.SupplierRepository;
import com.shopmanagement.soap.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Endpoint
@RequiredArgsConstructor
@Slf4j
public class SupplierPriceEndpoint {

    private static final String NAMESPACE_URI = "http://shopmanagement.com/soap/supplier";
    private static final String DEFAULT_CURRENCY = "USD";
    private static final int DEFAULT_DELIVERY_DAYS = 5;

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "GetSupplierPriceRequest")
    @ResponsePayload
    public GetSupplierPriceResponse getSupplierPrice(@RequestPayload GetSupplierPriceRequest request) {
        log.info("SOAP Request - Get Supplier Price: supplierCode={}, productSku={}", 
                request.getSupplierCode(), request.getProductSku());

        GetSupplierPriceResponse response = new GetSupplierPriceResponse();
        
        // Validate supplier
        Optional<Supplier> supplierOpt = supplierRepository.findByCode(request.getSupplierCode());
        if (supplierOpt.isEmpty()) {
            response.setStatus(ResponseStatus.SUPPLIER_NOT_FOUND);
            response.setMessage("Supplier not found with code: " + request.getSupplierCode());
            return response;
        }

        Supplier supplier = supplierOpt.get();
        
        // Check supplier status
        if (supplier.getStatus() != Supplier.SupplierStatus.APPROVED) {
            response.setStatus(ResponseStatus.SUPPLIER_INACTIVE);
            response.setMessage("Supplier is not active. Current status: " + supplier.getStatus());
            response.setSupplierCode(supplier.getCode());
            response.setSupplierName(supplier.getName());
            return response;
        }

        // Validate product
        Optional<Product> productOpt = productRepository.findBySku(request.getProductSku());
        if (productOpt.isEmpty()) {
            response.setStatus(ResponseStatus.PRODUCT_NOT_FOUND);
            response.setMessage("Product not found with SKU: " + request.getProductSku());
            response.setSupplierCode(supplier.getCode());
            response.setSupplierName(supplier.getName());
            return response;
        }

        Product product = productOpt.get();
        int quantity = request.getQuantity() != null ? request.getQuantity() : 1;
        
        // Calculate prices
        BigDecimal unitPrice = product.getPrice();
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
        
        // Apply bulk discount if quantity > 100
        if (quantity > 100) {
            totalPrice = totalPrice.multiply(BigDecimal.valueOf(0.95)); // 5% discount
        }

        // Build response
        response.setSupplierCode(supplier.getCode());
        response.setSupplierName(supplier.getName());
        response.setProductSku(product.getSku());
        response.setProductName(product.getName());
        response.setUnitPrice(unitPrice);
        response.setQuantity(quantity);
        response.setTotalPrice(totalPrice);
        response.setCurrency(DEFAULT_CURRENCY);
        response.setEstimatedDeliveryDays(DEFAULT_DELIVERY_DAYS);
        response.setInStock(product.getQuantity() >= quantity);
        response.setPriceValidUntil(LocalDate.now().plusDays(30));
        response.setStatus(ResponseStatus.SUCCESS);
        response.setMessage("Price quote generated successfully");

        log.info("SOAP Response - Price Quote: totalPrice={}, inStock={}", totalPrice, response.isInStock());
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "GetBulkSupplierPriceRequest")
    @ResponsePayload
    public GetBulkSupplierPriceResponse getBulkSupplierPrice(
            @RequestPayload GetBulkSupplierPriceRequest request) {
        log.info("SOAP Request - Get Bulk Supplier Price: supplierCode={}, items={}", 
                request.getSupplierCode(), request.getItems().size());

        GetBulkSupplierPriceResponse response = new GetBulkSupplierPriceResponse();
        
        // Validate supplier
        Optional<Supplier> supplierOpt = supplierRepository.findByCode(request.getSupplierCode());
        if (supplierOpt.isEmpty()) {
            response.setStatus(ResponseStatus.SUPPLIER_NOT_FOUND);
            response.setMessage("Supplier not found with code: " + request.getSupplierCode());
            return response;
        }

        Supplier supplier = supplierOpt.get();
        response.setSupplierCode(supplier.getCode());
        response.setSupplierName(supplier.getName());

        if (supplier.getStatus() != Supplier.SupplierStatus.APPROVED) {
            response.setStatus(ResponseStatus.SUPPLIER_INACTIVE);
            response.setMessage("Supplier is not active. Current status: " + supplier.getStatus());
            return response;
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (PriceRequestItem requestItem : request.getItems()) {
            PriceResponseItem responseItem = new PriceResponseItem();
            responseItem.setProductSku(requestItem.getProductSku());
            responseItem.setQuantity(requestItem.getQuantity());

            Optional<Product> productOpt = productRepository.findBySku(requestItem.getProductSku());
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                BigDecimal unitPrice = product.getPrice();
                BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(requestItem.getQuantity()));
                
                responseItem.setProductName(product.getName());
                responseItem.setUnitPrice(unitPrice);
                responseItem.setTotalPrice(itemTotal);
                responseItem.setInStock(product.getQuantity() >= requestItem.getQuantity());
                responseItem.setEstimatedDeliveryDays(DEFAULT_DELIVERY_DAYS);
                
                totalAmount = totalAmount.add(itemTotal);
            } else {
                responseItem.setProductName("UNKNOWN");
                responseItem.setUnitPrice(BigDecimal.ZERO);
                responseItem.setTotalPrice(BigDecimal.ZERO);
                responseItem.setInStock(false);
                responseItem.setEstimatedDeliveryDays(0);
            }
            
            response.getItems().add(responseItem);
        }

        // Apply 5% bulk discount if total > 1000
        if (totalAmount.compareTo(BigDecimal.valueOf(1000)) > 0) {
            totalAmount = totalAmount.multiply(BigDecimal.valueOf(0.95));
        }

        response.setTotalAmount(totalAmount);
        response.setCurrency(DEFAULT_CURRENCY);
        response.setStatus(ResponseStatus.SUCCESS);
        response.setMessage("Bulk price quote generated successfully");

        log.info("SOAP Response - Bulk Price Quote: totalAmount={}, items={}", 
                totalAmount, response.getItems().size());
        return response;
    }
}
