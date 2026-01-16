package com.shopmanagement.soap.model;

import jakarta.xml.bind.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "supplierCode", "supplierName", "productSku", "productName",
        "unitPrice", "quantity", "totalPrice", "currency",
        "estimatedDeliveryDays", "inStock", "priceValidUntil", "status", "message"
})
@XmlRootElement(name = "GetSupplierPriceResponse", namespace = "http://shopmanagement.com/soap/supplier")
public class GetSupplierPriceResponse {

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private String supplierCode;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private String supplierName;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private String productSku;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private String productName;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private BigDecimal unitPrice;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private int quantity;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private BigDecimal totalPrice;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private String currency;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private int estimatedDeliveryDays;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private boolean inStock;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    @XmlSchemaType(name = "date")
    private LocalDate priceValidUntil;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    @XmlSchemaType(name = "string")
    private ResponseStatus status;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private String message;
}
