package com.example.cleanpedidos;

import com.example.cleanpedidos.domain.entity.Pedido;
import com.example.cleanpedidos.domain.valueobject.Dinero;
import com.example.cleanpedidos.domain.valueobject.PedidoId;
import com.example.cleanpedidos.usecase.LineaPedidoDto;
import com.example.cleanpedidos.usecase.impl.CrearPedidoService;
import com.example.cleanpedidos.usecase.impl.PedidoNotFoundException;
import com.example.cleanpedidos.usecase.port.PedidoRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias del dominio y casos de uso — sin @SpringBootTest.
 * Demuestra que el círculo más interno es testeable de forma aislada.
 */
class CleanArchitectureTest {

    private PedidoRepositoryPort inMemoryRepo;
    private CrearPedidoService crearService;

    @BeforeEach
    void setUp() {
        Map<String, Pedido> store = new HashMap<>();

        inMemoryRepo = new PedidoRepositoryPort() {
            @Override
            public void guardar(Pedido pedido) {
                store.put(pedido.getId().toString(), pedido);
            }
            @Override
            public Optional<Pedido> buscarPorId(PedidoId id) {
                return Optional.ofNullable(store.get(id.toString()));
            }
            @Override
            public List<Pedido> buscarTodos() {
                return List.copyOf(store.values());
            }
        };

        crearService = new CrearPedidoService(inMemoryRepo);
    }

    // --- Tests del Aggregate Root (dominio puro) ---

    @Test
    void pedido_clienteVacio_debeLanzarExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new Pedido(PedidoId.nuevo(), ""));
    }

    @Test
    void pedido_confirmarSinLineas_debeLanzarExcepcion() {
        Pedido pedido = new Pedido(PedidoId.nuevo(), "Ana García");
        assertThrows(IllegalStateException.class, pedido::confirmar);
    }

    @Test
    void pedido_calcularTotal_correcto() {
        Pedido pedido = new Pedido(PedidoId.nuevo(), "Ana García");
        pedido.agregarLinea("Laptop", 2, new Dinero(new BigDecimal("1500.00")));
        pedido.agregarLinea("Mouse", 3, new Dinero(new BigDecimal("25.00")));
        // total = 2*1500 + 3*25 = 3000 + 75 = 3075
        assertEquals(new BigDecimal("3075.00"), pedido.calcularTotal().cantidad());
    }

    @Test
    void pedido_agregarLineaDespuesDeConfirmar_debeLanzarExcepcion() {
        Pedido pedido = new Pedido(PedidoId.nuevo(), "Ana García");
        pedido.agregarLinea("Laptop", 1, new Dinero(new BigDecimal("1500.00")));
        pedido.confirmar();
        assertThrows(IllegalStateException.class,
                () -> pedido.agregarLinea("Mouse", 1, new Dinero(new BigDecimal("25.00"))));
    }

    // --- Tests del caso de uso CrearPedido ---

    @Test
    void crearPedido_datosValidos_debeRetornarId() {
        List<LineaPedidoDto> lineas = List.of(
                new LineaPedidoDto("Laptop", 1, new BigDecimal("1500.00"))
        );
        PedidoId id = crearService.ejecutar("Ana García", lineas);
        assertNotNull(id);
        assertTrue(inMemoryRepo.buscarPorId(id).isPresent());
    }

    @Test
    void crearPedido_cantidadCero_debeLanzarExcepcion() {
        List<LineaPedidoDto> lineas = List.of(
                new LineaPedidoDto("Laptop", 0, new BigDecimal("1500.00"))
        );
        assertThrows(IllegalArgumentException.class,
                () -> crearService.ejecutar("Ana García", lineas));
    }
}
