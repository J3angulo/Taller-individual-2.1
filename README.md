# Reactive Orders API

API REST de pedidos con **Spring Boot 3.5 + WebFlux (Project Reactor)**, programación funcional (lambdas, `Predicate`, `Function`, `Consumer`, `Supplier`, Streams API) y pruebas con JUnit 5, Reactor Test y WebTestClient.
Práctica 2.1 – Programación Avanzada (NRC 36759), Universidad de las Fuerzas Armadas ESPE.
Autor: José Eduardo Angulo Lucas.

Los datos viven solo en memoria (sin base de datos).

## Requisitos
- JDK 21
- Maven 3.9+ (o el Maven integrado de IntelliJ IDEA)
- Conexión a Internet la primera vez (descarga de dependencias)

## Ejecutar
```bash
mvn clean test          # ejecuta las pruebas automatizadas
mvn spring-boot:run     # inicia la API en http://localhost:8080
```
En IntelliJ IDEA: abrir la carpeta como proyecto Maven y ejecutar `ReactiveOrdersApplication`.

## Endpoints
| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/pedidos` | 200, `Flux<Pedido>` con todos los pedidos |
| GET | `/api/pedidos/aprobados` | 200, pedidos APROBADOS con total >= 100 |
| GET | `/api/pedidos/{id}` | 200 si existe, 404 si no existe |
| GET | `/api/pedidos/eventos` | SSE (`text/event-stream`), un pedido por segundo (6 eventos) |
| GET | `/api/pedidos/clientes-aprobados` | (apoyo) clientes en mayúsculas, sin duplicados, ordenados (Streams API) |
| GET | `/api/estado` | (apoyo) mensaje de estado obtenido con `Supplier` |

## Ejemplos de solicitudes
```bash
curl -i http://localhost:8080/api/pedidos
curl -i http://localhost:8080/api/pedidos/aprobados
curl -i http://localhost:8080/api/pedidos/1
curl -i http://localhost:8080/api/pedidos/999        # 404
curl -N http://localhost:8080/api/pedidos/eventos    # -N desactiva el búfer: los eventos llegan uno por segundo
```
En Windows PowerShell use `curl.exe` en lugar de `curl`.

## Probar SSE
Con `curl -N` (o abriendo la URL en el navegador) debe verse una línea `data:{...}` nueva cada segundo, no una respuesta JSON única.

## Datos iniciales
| id | cliente | total | estado |
|---|---|---|---|
| 1 | Carlos Mendoza | 150.00 | APROBADO |
| 2 | Ana Torres | 100.00 | APROBADO |
| 3 | Luis Paredes | 75.50 | APROBADO |
| 4 | Carlos Mendoza | 220.00 | APROBADO |
| 5 | María Vera | 300.00 | PENDIENTE |
| 6 | Ana Torres | 45.00 | PENDIENTE |

## Pruebas
- `PedidoServiceTest`: 5 pruebas unitarias (patrón AAA, `StepVerifier`).
- `PedidoControllerTest`: 3 pruebas de integración HTTP con `WebTestClient`.

## Capturas
La carpeta `screenshots/` está reservada para las capturas reales de la ejecución.
