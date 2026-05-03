package com.example.cleanpedidos.usecase;

import java.math.BigDecimal;

/**
 * DTO de entrada para el caso de uso CrearPedido.
 * Vive en el círculo Use Cases (no en el dominio ni en los adapters).
 */
public record LineaPedidoDto(String productoNombre, int cantidad, BigDecimal precioUnitario) {
}
