package com.shopmanagement.soap.model;

import jakarta.xml.bind.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"supplierCode", "productSku", "quantity"})
@XmlRootElement(name = "GetSupplierPriceRequest", namespace = "http://shopmanagement.com/soap/supplier")
public class GetSupplierPriceRequest {

    @XmlElement(required = true, namespace = "http://shopmanagement.com/soap/supplier")
    private String supplierCode;

    @XmlElement(required = true, namespace = "http://shopmanagement.com/soap/supplier")
    private String productSku;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private Integer quantity = 1;
}
