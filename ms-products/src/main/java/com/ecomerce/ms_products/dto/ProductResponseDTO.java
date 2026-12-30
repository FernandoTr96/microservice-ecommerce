package com.ecomerce.ms_products.dto;

import java.math.BigDecimal;

public record ProductResponseDTO(
        String id,
        String sku,
        String name,
        String description,
        BigDecimal price
) { }
