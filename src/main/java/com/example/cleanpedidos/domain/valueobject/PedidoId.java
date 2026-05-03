package com.example.cleanpedidos.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object — identidad tipada del pedido.
 * Círculo: Entities (más interno).
 * Sin imports de ningún framework externo.
 */
public record PedidoId(UUID valor) {

    public PedidoId {
        Objects.requireNonNull(valor, "PedidoId no puede ser nulo");
    }

    public static PedidoId nuevo() {
        return new PedidoId(UUID.randomUUID());
    }

    public static PedidoId de(String uuid) {
        return new PedidoId(UUID.fromString(uuid));
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
