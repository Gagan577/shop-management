package com.shopmanagement.soap.model;

import jakarta.xml.bind.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "supplierCode", "supplierName", "items", "totalAmount", "currency", "status", "message"
})
@XmlRootElement(name = "GetBulkSupplierPriceResponse", namespace = "http://shopmanagement.com/soap/supplier")
public class GetBulkSupplierPriceResponse {

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private String supplierCode;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private String supplierName;

    @XmlElement(name = "items", namespace = "http://shopmanagement.com/soap/supplier")
    private List<PriceResponseItem> items = new ArrayList<>();

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private BigDecimal totalAmount;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private String currency;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    @XmlSchemaType(name = "string")
    private ResponseStatus status;

    @XmlElement(namespace = "http://shopmanagement.com/soap/supplier")
    private String message;
}
