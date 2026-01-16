package com.shopmanagement.soap.model;

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlEnumValue;
import jakarta.xml.bind.annotation.XmlType;

@XmlType(name = "ResponseStatus", namespace = "http://shopmanagement.com/soap/supplier")
@XmlEnum
public enum ResponseStatus {

    @XmlEnumValue("SUCCESS")
    SUCCESS("SUCCESS"),

    @XmlEnumValue("SUPPLIER_NOT_FOUND")
    SUPPLIER_NOT_FOUND("SUPPLIER_NOT_FOUND"),

    @XmlEnumValue("PRODUCT_NOT_FOUND")
    PRODUCT_NOT_FOUND("PRODUCT_NOT_FOUND"),

    @XmlEnumValue("SUPPLIER_INACTIVE")
    SUPPLIER_INACTIVE("SUPPLIER_INACTIVE"),

    @XmlEnumValue("PRICE_UNAVAILABLE")
    PRICE_UNAVAILABLE("PRICE_UNAVAILABLE"),

    @XmlEnumValue("ERROR")
    ERROR("ERROR");

    private final String value;

    ResponseStatus(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static ResponseStatus fromValue(String v) {
        for (ResponseStatus c : ResponseStatus.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }
}
