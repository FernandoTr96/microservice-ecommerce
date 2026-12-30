package com.ecomerce.ms_orders.service.impl;

import com.ecomerce.ms_orders.dto.OrderRequestDTO;
import com.ecomerce.ms_orders.dto.OrderResponseDTO;
import com.ecomerce.ms_orders.dto.ProductResponseDTO;
import com.ecomerce.ms_orders.exception.InsufficientStockException;
import com.ecomerce.ms_orders.exception.InventoryServiceException;
import com.ecomerce.ms_orders.exception.OrdersDisabledException;
import com.ecomerce.ms_orders.exception.ProductServiceException;
import com.ecomerce.ms_orders.exception.ResourceNotFoundException;
import com.ecomerce.ms_orders.mapper.OrderMapper;
import com.ecomerce.ms_orders.model.Order;
import com.ecomerce.ms_orders.repository.OrderRepository;
import com.ecomerce.ms_orders.service.OrderService;
import com.ecomerce.ms_orders.service.client.InventoryClient;
import com.ecomerce.ms_orders.service.client.ProductClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RefreshScope
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final InventoryClient inventoryClient;
    private final ProductClient productClient;
//    private final WebClient inventoryBuilder;

    @Value("${order.enabled: true}")
    private boolean enableOrders;

    @Override
    @Transactional
    public OrderResponseDTO placeOrder(OrderRequestDTO orderRequest) {

        if(!enableOrders) throw new OrdersDisabledException();

        log.info("Colocando nueva orden...");
        // Mapeo manual de items para asegurar la lista
        Order order = orderMapper.toOrder(orderRequest);
        // Precios antes de tocar el stock: si falta un producto no se reduce nada
        for (var item : order.getOrderLineItemsList()) item.setPrice(fetchPrice(item.getSku()));
        for (var item : order.getOrderLineItemsList()){
            String sku = item.getSku();
            Integer quantity =  item.getQuantity();
            try {
//                inventoryBuilder.put().uri("/api/v1/inventory/" + sku + "/reduce", uriBuilder -> uriBuilder.queryParam("quantity", quantity).build()).retrieve().bodyToMono(String.class).block();
                inventoryClient.reduceStock(sku, quantity);
            }catch (WebClientResponseException e){
                log.info("Error al reducir stock para el producto {} : {}", sku, e.getMessage());
                if (e.getStatusCode() == HttpStatus.NOT_FOUND) throw new ResourceNotFoundException("Inventory", "sku", sku);
                if (e.getStatusCode() == HttpStatus.CONFLICT) throw new InsufficientStockException(sku, quantity);
                throw new InventoryServiceException(sku);
            }catch (WebClientRequestException e){
                log.error("Sin respuesta de inventario para el producto {} : {}", sku, e.getMessage());
                throw new InventoryServiceException(sku);
            }
        }
        order.setOrderNumber(UUID.randomUUID().toString());
        // Guardamos y capturamos la entidad persistida
        Order savedOrder = orderRepository.save(order);
        log.info("Orden guardada con éxito. ID: {}", savedOrder.getId());
        return orderMapper.toOrderResponse(savedOrder);
    }

    private BigDecimal fetchPrice(String sku) {
        try {
            ProductResponseDTO product = productClient.getBySku(sku);
            if (product == null || product.price() == null) throw new ProductServiceException(sku);
            return product.price();
        }catch (WebClientResponseException e){
            log.warn("Error al consultar el producto {} : {}", sku, e.getMessage());
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) throw new ResourceNotFoundException("Product", "sku", sku);
            throw new ProductServiceException(sku);
        }catch (WebClientRequestException e){
            log.error("Sin respuesta de productos para el producto {} : {}", sku, e.getMessage());
            throw new ProductServiceException(sku);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAllOrders() {
        return orderRepository.findAll().stream()
        .map(orderMapper::toOrderResponse)
        .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden", "id", id));
        return orderMapper.toOrderResponse(order);
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Orden", "id", id);
        }
        orderRepository.deleteById(id);
        log.info("Orden eliminada. ID: {}", id);
    }
}
