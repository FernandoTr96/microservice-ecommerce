package com.ecomerce.ms_products.controller;

import com.ecomerce.ms_products.dto.ProductRequestDTO;
import com.ecomerce.ms_products.dto.ProductResponseDTO;
import com.ecomerce.ms_products.service.ProductService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SuppressWarnings("unused")
@RequiredArgsConstructor
@RefreshScope
@RestController
@RequestMapping("/api/v1/product")
public class ProductController {

    @Value("${app.maintenance.message: Sistema Operativo}")
    private String maintenanceMessage;
    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponseDTO create(@RequestBody @Valid ProductRequestDTO request){
        return productService.create(request);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ProductResponseDTO> getAll(HttpServletResponse response){
        response.addHeader("X-Maintenance-Message", maintenanceMessage);
        return productService.list();
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponseDTO get(@PathVariable String id){
        return productService.findById(id);
    }

    @GetMapping("/sku/{sku}")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponseDTO getBySku(@PathVariable String sku){
        return productService.findBySku(sku);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponseDTO delete(@PathVariable String id){
        return productService.delete(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponseDTO update(@PathVariable String id, @RequestBody @Valid  ProductRequestDTO request){
        return productService.update(id,request);
    }
}
