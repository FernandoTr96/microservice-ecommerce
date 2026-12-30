package com.ecomerce.ms_orders.service.client;

import com.ecomerce.ms_orders.dto.ProductResponseDTO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

public interface ProductClient {
    @GetExchange("/api/v1/product/sku/{sku}")
    ProductResponseDTO getBySku(@PathVariable String sku);
}
