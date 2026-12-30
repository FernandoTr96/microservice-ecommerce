package com.ecomerce.ms_orders.dto;

import java.math.BigDecimal;

public record ProductResponseDTO(
        String sku,
        BigDecimal price
) { }
