package com.example.cleanpedidos.adapter.out.persistence;

import com.example.cleanpedidos.domain.entity.Pedido;
import com.example.cleanpedidos.domain.valueobject.Dinero;
import com.example.cleanpedidos.domain.valueobject.EstadoPedido;
import com.example.cleanpedidos.domain.valueobject.PedidoId;
import com.example.cleanpedidos.usecase.port.PedidoRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador de persistencia (Driven Adapter) — implementa el puerto de salida.
 * Traduce entre Pedido (dominio) y PedidoJpaEntity (JPA).
 * Círculo: Frameworks & Drivers.
 */
@Component
public class PedidoRepositoryAdapter implements PedidoRepositoryPort {

    private final PedidoJpaRepository jpa;

    public PedidoRepositoryAdapter(PedidoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void guardar(Pedido pedido) {
        jpa.save(toEntity(pedido));
    }

    @Override
    public Optional<Pedido> buscarPorId(PedidoId id) {
        return jpa.findById(id.toString()).map(this::toDomain);
    }

    @Override
    public List<Pedido> buscarTodos() {
        return jpa.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    // --- Mappers ---

    private PedidoJpaEntity toEntity(Pedido p) {
        PedidoJpaEntity entity = new PedidoJpaEntity(
                p.getId().toString(),
                p.getClienteNombre(),
                p.getEstado().name()
        );

        List<PedidoJpaEntity.LineaPedidoEmbedded> lineas = p.getLineas().stream()
                .map(l -> new PedidoJpaEntity.LineaPedidoEmbedded(
                        l.productoNombre(),
                        l.cantidad(),
                        l.precioUnitario().cantidad()
                ))
                .toList();

        entity.setLineas(lineas);
        return entity;
    }

    private Pedido toDomain(PedidoJpaEntity e) {
        Pedido pedido = new Pedido(
                PedidoId.de(e.getId()),
                e.getClienteNombre()
        );

        e.getLineas().forEach(l ->
                pedido.agregarLinea(
                        l.getProductoNombre(),
                        l.getCantidad(),
                        new Dinero(l.getPrecioUnitario())
                )
        );

        // Restaurar estado
        if (EstadoPedido.CONFIRMADO.name().equals(e.getEstado())) {
            pedido.confirmar();
        } else if (EstadoPedido.CANCELADO.name().equals(e.getEstado())) {
            pedido.confirmar();
            pedido.cancelar();
        }

        return pedido;
    }
}
