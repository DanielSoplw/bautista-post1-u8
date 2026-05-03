package com.example.cleanpedidos.usecase.impl;

/**
 * Excepción del círculo Use Cases — lanzada cuando no se encuentra un pedido.
 */
public class PedidoNotFoundException extends RuntimeException {
    public PedidoNotFoundException(String mensaje) {
        super(mensaje);
    }
}
