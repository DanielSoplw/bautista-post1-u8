package com.example.cleanpedidos.config;

import com.example.cleanpedidos.usecase.ConsultarPedidoUseCase;
import com.example.cleanpedidos.usecase.CrearPedidoUseCase;
import com.example.cleanpedidos.usecase.impl.ConsultarPedidoService;
import com.example.cleanpedidos.usecase.impl.CrearPedidoService;
import com.example.cleanpedidos.usecase.port.PedidoRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de Spring — único punto donde el framework "conoce" los use cases.
 * Los servicios de dominio son POJOs puros registrados explícitamente como Beans.
 */
@Configuration
public class PedidoConfiguration {

    @Bean
    public CrearPedidoUseCase crearPedidoUseCase(PedidoRepositoryPort repo) {
        return new CrearPedidoService(repo);
    }

    @Bean
    public ConsultarPedidoUseCase consultarPedidoUseCase(PedidoRepositoryPort repo) {
        return new ConsultarPedidoService(repo);
    }
}
