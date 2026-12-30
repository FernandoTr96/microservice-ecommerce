package com.ecomerce.ms_products.model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Document(value = "product")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class Product {
    @Id
    private String id;
    // sparse: los productos antiguos sin sku no chocan con el indice unico
    @Indexed(unique = true, sparse = true)
    private String sku;
    private String name;
    private String description;
    private BigDecimal price;
}
