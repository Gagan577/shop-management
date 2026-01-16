package com.shopmanagement.soap.model;

import jakarta.xml.bind.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"supplierCode", "items"})
@XmlRootElement(name = "GetBulkSupplierPriceRequest", namespace = "http://shopmanagement.com/soap/supplier")
public class GetBulkSupplierPriceRequest {

    @XmlElement(required = true, namespace = "http://shopmanagement.com/soap/supplier")
    private String supplierCode;

    @XmlElement(name = "items", namespace = "http://shopmanagement.com/soap/supplier")
    private List<PriceRequestItem> items = new ArrayList<>();
}
