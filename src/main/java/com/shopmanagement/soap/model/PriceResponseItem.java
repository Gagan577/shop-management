package com.shopmanagement.soap.model;

import jakarta.xml.bind.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PriceResponseItem", propOrder = {
        "productSku", "productName", "unitPrice", "quantity", "totalPrice", "inStock", "estimatedDeliveryDays"
})
public class PriceResponseItem {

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
    private boolean inStock;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private int estimatedDeliveryDays;
}
