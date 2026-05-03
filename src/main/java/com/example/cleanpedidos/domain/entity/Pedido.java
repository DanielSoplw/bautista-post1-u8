package com.example.cleanpedidos.domain.entity;

import com.example.cleanpedidos.domain.valueobject.Dinero;
import com.example.cleanpedidos.domain.valueobject.EstadoPedido;
import com.example.cleanpedidos.domain.valueobject.LineaPedido;
import com.example.cleanpedidos.domain.valueobject.PedidoId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Aggregate Root — controla todas las modificaciones sobre sus líneas.
 * Círculo: Entities (más interno de todos).
 * Sin anotaciones JPA ni Spring — POJO puro.
 */
public class Pedido {

    private final PedidoId id;
    private final String clienteNombre;
    private final List<LineaPedido> lineas = new ArrayList<>();
    private EstadoPedido estado = EstadoPedido.BORRADOR;

    public Pedido(PedidoId id, String clienteNombre) {
        Objects.requireNonNull(id, "El id del pedido es obligatorio");
        if (clienteNombre == null || clienteNombre.isBlank())
            throw new IllegalArgumentException("El cliente es obligatorio");
        this.id = id;
        this.clienteNombre = clienteNombre;
    }

    // --- Comportamiento de dominio ---

    public void agregarLinea(String producto, int cantidad, Dinero precio) {
        if (estado != EstadoPedido.BORRADOR)
            throw new IllegalStateException(
                    "Solo se pueden agregar líneas en estado BORRADOR");
        if (cantidad <= 0)
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        lineas.add(new LineaPedido(producto, cantidad, precio));
    }

    public void confirmar() {
        if (lineas.isEmpty())
            throw new IllegalStateException(
                    "No se puede confirmar un pedido sin líneas");
        this.estado = EstadoPedido.CONFIRMADO;
    }

    public void cancelar() {
        if (estado == EstadoPedido.CANCELADO)
            throw new IllegalStateException("El pedido ya está cancelado");
        this.estado = EstadoPedido.CANCELADO;
    }

    public Dinero calcularTotal() {
        return lineas.stream()
                .map(LineaPedido::subtotal)
                .reduce(Dinero.CERO, Dinero::sumar);
    }

    // --- Getters (sin setters — estado controlado por métodos de dominio) ---

    public PedidoId getId() { return id; }
    public String getClienteNombre() { return clienteNombre; }
    public EstadoPedido getEstado() { return estado; }
    public List<LineaPedido> getLineas() { return Collections.unmodifiableList(lineas); }
}
