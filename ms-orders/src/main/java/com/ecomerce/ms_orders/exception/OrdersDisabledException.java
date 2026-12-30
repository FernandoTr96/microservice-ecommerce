package com.ecomerce.ms_orders.exception;

public class OrdersDisabledException extends RuntimeException {

    public OrdersDisabledException() {
        super("El servicio de pedidos esta actualmente en mantenimiento");
    }
}
