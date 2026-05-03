package com.example.cleanpedidos.usecase;

import com.example.cleanpedidos.domain.valueobject.PedidoId;

import java.util.List;

/**
 * Puerto de entrada — interfaz del caso de uso crear pedido.
 * Círculo: Use Cases.
 */
public interface CrearPedidoUseCase {
    PedidoId ejecutar(String clienteNombre, List<LineaPedidoDto> lineas);
}
