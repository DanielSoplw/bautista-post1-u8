package com.example.cleanpedidos.adapter.in.web;

import com.example.cleanpedidos.adapter.in.web.dto.CrearPedidoRequest;
import com.example.cleanpedidos.adapter.in.web.dto.PedidoResponse;
import com.example.cleanpedidos.domain.valueobject.PedidoId;
import com.example.cleanpedidos.usecase.ConsultarPedidoUseCase;
import com.example.cleanpedidos.usecase.CrearPedidoUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Adaptador web (Driving Adapter) — Interface Adapters circle.
 * Traduce peticiones HTTP en llamadas a los casos de uso.
 * No contiene lógica de negocio.
 */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final CrearPedidoUseCase crearUseCase;
    private final ConsultarPedidoUseCase consultarUseCase;

    public PedidoController(CrearPedidoUseCase crearUseCase,
                            ConsultarPedidoUseCase consultarUseCase) {
        this.crearUseCase = crearUseCase;
        this.consultarUseCase = consultarUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> crear(@RequestBody CrearPedidoRequest req) {
        PedidoId id = crearUseCase.ejecutar(req.clienteNombre(), req.lineas());
        return Map.of("pedidoId", id.toString());
    }

    @GetMapping("/{id}")
    public PedidoResponse buscar(@PathVariable String id) {
        return PedidoResponse.desde(
                consultarUseCase.buscarPorId(PedidoId.de(id)));
    }

    @GetMapping
    public List<PedidoResponse> listar() {
        return consultarUseCase.listarTodos().stream()
                .map(PedidoResponse::desde)
                .toList();
    }
}
