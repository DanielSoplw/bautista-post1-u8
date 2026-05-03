package com.example.cleanpedidos.adapter.in.web.dto;

import com.example.cleanpedidos.domain.entity.Pedido;
import com.example.cleanpedidos.domain.valueobject.LineaPedido;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO de salida HTTP — transforma el Aggregate Root en una respuesta JSON.
 * Círculo: Interface Adapters.
 */
public record PedidoResponse(
        String id,
        String clienteNombre,
        String estado,
        List<LineaResponse> lineas,
        BigDecimal total
) {
    public record LineaResponse(String productoNombre, int cantidad, BigDecimal precioUnitario, BigDecimal subtotal) {}

    public static PedidoResponse desde(Pedido pedido) {
        List<LineaResponse> lineasDto = pedido.getLineas().stream()
                .map(l -> new LineaResponse(
                        l.productoNombre(),
                        l.cantidad(),
                        l.precioUnitario().cantidad(),
                        l.subtotal().cantidad()
                ))
                .toList();

        return new PedidoResponse(
                pedido.getId().toString(),
                pedido.getClienteNombre(),
                pedido.getEstado().name(),
                lineasDto,
                pedido.calcularTotal().cantidad()
        );
    }
}
