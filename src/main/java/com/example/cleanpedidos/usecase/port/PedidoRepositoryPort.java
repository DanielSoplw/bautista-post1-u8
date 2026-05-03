package com.example.cleanpedidos.usecase.port;

import com.example.cleanpedidos.domain.entity.Pedido;
import com.example.cleanpedidos.domain.valueobject.PedidoId;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida — define lo que el círculo Use Cases necesita
 * de la capa de persistencia, sin conocer su implementación.
 * Círculo: Use Cases.
 */
public interface PedidoRepositoryPort {
    void guardar(Pedido pedido);
    Optional<Pedido> buscarPorId(PedidoId id);
    List<Pedido> buscarTodos();
}
