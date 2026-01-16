package com.shopmanagement.soap.model;

import jakarta.xml.bind.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PriceRequestItem", propOrder = {"productSku", "quantity"})
public class PriceRequestItem {

    @XmlElement(required = true, namespace = "http://shopmanagement.com/soap/supplier")
    private String productSku;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private int quantity;
}
