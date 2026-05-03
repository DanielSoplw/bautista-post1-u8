package com.example.cleanpedidos.adapter.in.web.dto;

import com.example.cleanpedidos.usecase.LineaPedidoDto;

import java.util.List;

/**
 * DTO de entrada HTTP — pertenece al círculo Interface Adapters.
 * Traduce el JSON entrante al formato que espera el Use Case.
 */
public record CrearPedidoRequest(String clienteNombre, List<LineaPedidoDto> lineas) {
}
