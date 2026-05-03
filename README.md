# Sistema de Pedidos — Clean Architecture

Laboratorio Post-Contenido 1 | Unidad 8: Patrones Arquitectónicos II  
Ingeniería de Sistemas — Universidad Francisco de Paula Santander

## Arquitectura Implementada

Este proyecto implementa un sistema de gestión de pedidos con **Clean Architecture** (Uncle Bob), organizado en cuatro círculos concéntricos donde las dependencias del código solo apuntan hacia adentro.

```
┌──────────────────────────────────────────────────────────────────┐
│               Frameworks & Drivers (más externo)                 │
│   Spring Boot | H2 | PedidoJpaEntity | PedidoJpaRepository      │
│                                                                  │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │              Interface Adapters                            │  │
│  │  PedidoController | PedidoRepositoryAdapter               │  │
│  │  CrearPedidoRequest | PedidoResponse | GlobalExHandler     │  │
│  │                                                            │  │
│  │  ┌──────────────────────────────────────────────────────┐  │  │
│  │  │                  Use Cases                           │  │  │
│  │  │  CrearPedidoUseCase | ConsultarPedidoUseCase         │  │  │
│  │  │  CrearPedidoService | ConsultarPedidoService         │  │  │
│  │  │  PedidoRepositoryPort | LineaPedidoDto               │  │  │
│  │  │                                                      │  │  │
│  │  │  ┌────────────────────────────────────────────────┐  │  │  │
│  │  │  │           Entities (más interno)               │  │  │  │
│  │  │  │   Pedido (Aggregate Root)                      │  │  │  │
│  │  │  │   PedidoId | Dinero | LineaPedido              │  │  │  │
│  │  │  │   EstadoPedido                                 │  │  │  │
│  │  │  │   ← Sin imports de Spring ni JPA →            │  │  │  │
│  │  │  └────────────────────────────────────────────────┘  │  │  │
│  │  └──────────────────────────────────────────────────────┘  │  │
│  └────────────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────────┘

Regla de Dependencia: el código fuente solo apunta hacia adentro.
Entities no conoce a nadie. Use Cases conoce Entities. Adapters conocen Use Cases.
```

## Prerrequisitos

- Java JDK 17+
- Maven 3.8+

## Ejecución

```bash
git clone https://github.com/TU_USUARIO/apellido-post1-u8.git
cd apellido-post1-u8
mvn clean package -DskipTests
java -jar target/cleanpedidos-1.0.0.jar
```

O directamente:
```bash
mvn spring-boot:run
```

La aplicación queda en `http://localhost:8080`.  
Consola H2: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:cleanpedidosdb`)

## Endpoints

| Método | Ruta | Descripción | Respuesta |
|--------|------|-------------|-----------|
| POST | `/api/pedidos` | Crea un pedido con líneas | 201 Created + UUID |
| GET | `/api/pedidos` | Lista todos los pedidos | 200 OK |
| GET | `/api/pedidos/{id}` | Consulta pedido por UUID | 200 / 404 |

## Pruebas con curl

```bash
# Crear un pedido
curl -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{
    "clienteNombre": "Ana García",
    "lineas": [
      {"productoNombre": "Laptop", "cantidad": 1, "precioUnitario": 1500.00},
      {"productoNombre": "Mouse", "cantidad": 2, "precioUnitario": 25.00}
    ]
  }'

# Listar todos los pedidos
curl http://localhost:8080/api/pedidos

# Consultar pedido por ID (usar el UUID retornado en el POST)
curl http://localhost:8080/api/pedidos/{pedidoId}

# Error: clienteNombre vacío (retorna 400)
curl -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{"clienteNombre": "", "lineas": [{"productoNombre": "Laptop", "cantidad": 1, "precioUnitario": 1500.00}]}'

# Error: cantidad <= 0 (retorna 400)
curl -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{"clienteNombre": "Ana García", "lineas": [{"productoNombre": "Laptop", "cantidad": 0, "precioUnitario": 1500.00}]}'

# Error: ID inexistente (retorna 404)
curl http://localhost:8080/api/pedidos/00000000-0000-0000-0000-000000000000
```

## Ejecutar pruebas unitarias

```bash
mvn test
```

Las pruebas en `CleanArchitectureTest` validan el dominio y los casos de uso **sin levantar Spring Boot**, usando un repositorio en memoria.

## Estructura de Paquetes

```
src/main/java/com/example/cleanpedidos/
├── CleanPedidosApplication.java
│
├── domain/                              ← Círculo Entities (más interno)
│   ├── entity/
│   │   └── Pedido.java                 ← Aggregate Root
│   └── valueobject/
│       ├── PedidoId.java               ← Value Object (record)
│       ├── Dinero.java                 ← Value Object (record)
│       ├── LineaPedido.java            ← Value Object (record)
│       └── EstadoPedido.java           ← Enum de dominio
│
├── usecase/                            ← Círculo Use Cases
│   ├── CrearPedidoUseCase.java         ← Interfaz (puerto de entrada)
│   ├── ConsultarPedidoUseCase.java     ← Interfaz (puerto de entrada)
│   ├── LineaPedidoDto.java             ← DTO interno del use case
│   ├── port/
│   │   └── PedidoRepositoryPort.java   ← Puerto de salida
│   └── impl/
│       ├── CrearPedidoService.java     ← POJO puro, sin @Service
│       ├── ConsultarPedidoService.java ← POJO puro, sin @Service
│       └── PedidoNotFoundException.java
│
├── adapter/                            ← Círculo Interface Adapters
│   ├── in/web/
│   │   ├── PedidoController.java       ← Driving adapter (REST)
│   │   ├── GlobalExceptionHandler.java
│   │   └── dto/
│   │       ├── CrearPedidoRequest.java
│   │       └── PedidoResponse.java
│   └── out/persistence/
│       ├── PedidoJpaEntity.java        ← @Entity vive solo aquí
│       ├── PedidoJpaRepository.java
│       └── PedidoRepositoryAdapter.java ← Driven adapter
│
└── config/
    └── PedidoConfiguration.java        ← Wiring explícito de Spring
```

## Diferencias con Arquitectura Hexagonal (U7 Post-2)

| Aspecto | Hexagonal (U7) | Clean Architecture (U8) |
|---------|---------------|------------------------|
| Modelo de dominio | POJO simple | Aggregate Root + Value Objects inmutables |
| Identidad | `Long id` | `PedidoId` (Value Object tipado) |
| Reglas de negocio | En el servicio | Dentro del Aggregate Root |
| Records Java | No usados | `PedidoId`, `Dinero`, `LineaPedido` |
| Validación | En servicio | En constructores del dominio |
