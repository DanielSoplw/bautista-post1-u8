package com.example.cleanpedidos.usecase;

import com.example.cleanpedidos.domain.entity.Pedido;
import com.example.cleanpedidos.domain.valueobject.PedidoId;

import java.util.List;

/**
 * Puerto de entrada — interfaz del caso de uso consultar pedidos.
 * Círculo: Use Cases.
 */
public interface ConsultarPedidoUseCase {
    Pedido buscarPorId(PedidoId id);
    List<Pedido> listarTodos();
}
