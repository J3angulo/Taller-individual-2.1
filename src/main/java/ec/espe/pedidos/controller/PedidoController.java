package ec.espe.pedidos.controller;

import ec.espe.pedidos.model.Pedido;
import ec.espe.pedidos.service.PedidoService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Capa HTTP: solo traduce solicitudes a llamadas del servicio.
 * Los métodos devuelven Publishers y WebFlux se encarga de suscribirse a ellos.
 */
@RestController
@RequestMapping("/api")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // Endpoint 1
    @GetMapping("/pedidos")
    public Flux<Pedido> listarTodos() {
        return pedidoService.obtenerTodos();
    }

    // Endpoint 2
    @GetMapping("/pedidos/aprobados")
    public Flux<Pedido> listarAprobados() {
        return pedidoService.obtenerAprobados();
    }

    // Endpoint 3: 200 si existe, 404 si no
    @GetMapping("/pedidos/{id}")
    public Mono<ResponseEntity<Pedido>> buscarPorId(@PathVariable Long id) {
        return pedidoService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    // Endpoint 4: Server-Sent Events
    @GetMapping(value = "/pedidos/eventos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Pedido> eventos() {
        return pedidoService.obtenerEventos();
    }

    // Endpoints de apoyo (Streams API y Supplier)
    @GetMapping("/pedidos/clientes-aprobados")
    public Mono<List<String>> clientesAprobados() {
        return Mono.fromSupplier(pedidoService::obtenerClientesAprobados);
    }

    @GetMapping("/estado")
    public Mono<String> estado() {
        return pedidoService.obtenerEstado();
    }
}
