package com.ecomerce.ms_orders.exception;

import lombok.Getter;

@Getter
public class InsufficientStockException extends RuntimeException {

    private final String sku;
    private final Integer requestedQuantity;

    public InsufficientStockException(
            String sku,
            Integer requestedQuantity) {

        super(String.format(
                "Insufficient stock for SKU '%s'. Requested: %d",
                sku,
                requestedQuantity
        ));

        this.sku = sku;
        this.requestedQuantity = requestedQuantity;
    }
}