package com.ecomerce.ms_orders.exception;

import lombok.Getter;

@Getter
public class ProductServiceException extends RuntimeException {

    private final String sku;

    public ProductServiceException(String sku) {
        super(String.format("Error communicating with Product Service for SKU '%s'", sku));
        this.sku = sku;
    }
}
