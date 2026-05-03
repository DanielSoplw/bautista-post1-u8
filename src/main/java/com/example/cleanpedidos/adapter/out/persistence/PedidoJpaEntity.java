package com.example.cleanpedidos.adapter.out.persistence;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA — las anotaciones de persistencia viven SOLO aquí.
 * Círculo: Frameworks & Drivers (más externo).
 */
@Entity
@Table(name = "pedidos")
public class PedidoJpaEntity {

    @Id
    private String id;

    private String clienteNombre;
    private String estado;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "lineas_pedido", joinColumns = @JoinColumn(name = "pedido_id"))
    private List<LineaPedidoEmbedded> lineas = new ArrayList<>();

    public PedidoJpaEntity() {}

    public PedidoJpaEntity(String id, String clienteNombre, String estado) {
        this.id = id;
        this.clienteNombre = clienteNombre;
        this.estado = estado;
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public List<LineaPedidoEmbedded> getLineas() { return lineas; }
    public void setLineas(List<LineaPedidoEmbedded> lineas) { this.lineas = lineas; }

    // --- Embeddable para líneas ---

    @Embeddable
    public static class LineaPedidoEmbedded {
        private String productoNombre;
        private int cantidad;
        private BigDecimal precioUnitario;

        public LineaPedidoEmbedded() {}

        public LineaPedidoEmbedded(String productoNombre, int cantidad, BigDecimal precioUnitario) {
            this.productoNombre = productoNombre;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
        }

        public String getProductoNombre() { return productoNombre; }
        public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }

        public int getCantidad() { return cantidad; }
        public void setCantidad(int cantidad) { this.cantidad = cantidad; }

        public BigDecimal getPrecioUnitario() { return precioUnitario; }
        public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
    }
}
