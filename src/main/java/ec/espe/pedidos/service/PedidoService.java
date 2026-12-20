package ec.espe.pedidos.service;

import ec.espe.pedidos.model.Pedido;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Lógica de procesamiento de pedidos. Combina programación funcional
 * (lambdas, interfaces funcionales y Streams API) con programación reactiva
 * (Mono y Flux de Project Reactor). Los datos se almacenan solo en memoria.
 */
@Service
public class PedidoService {

    private static final double TOTAL_MINIMO = 100.0;

    /** Colección inmutable: las operaciones nunca modifican la fuente original. */
    private final List<Pedido> pedidos = List.of(
            new Pedido(1L, "Carlos Mendoza", 150.00, Pedido.APROBADO),
            new Pedido(2L, "Ana Torres", 100.00, Pedido.APROBADO),
            new Pedido(3L, "Luis Paredes", 75.50, Pedido.APROBADO),
            new Pedido(4L, "Carlos Mendoza", 220.00, Pedido.APROBADO),
            new Pedido(5L, "María Vera", 300.00, Pedido.PENDIENTE),
            new Pedido(6L, "Ana Torres", 45.00, Pedido.PENDIENTE)
    );

    // ---------------------------------------------------------------
    // Interfaces funcionales
    // ---------------------------------------------------------------

    /** Predicate: pedido APROBADO con total mayor o igual a 100. */
    private final Predicate<Pedido> aprobadoConTotalMinimo =
            p -> Pedido.APROBADO.equals(p.getEstado()) && p.getTotal() >= TOTAL_MINIMO;

    /** Function: nombre del cliente en mayúsculas. */
    private final Function<Pedido, String> clienteEnMayusculas =
            p -> p.getCliente().toUpperCase();

    /** Consumer: resumen del pedido en consola. */
    private final Consumer<Pedido> mostrarResumen =
            p -> System.out.println("[RESUMEN] Pedido #" + p.getId() + " | " + p.getCliente()
                    + " | $" + p.getTotal() + " | " + p.getEstado());

    /** Supplier: mensaje descriptivo del estado de la aplicación. */
    private final Supplier<String> mensajeEstado =
            () -> "API reactiva de pedidos operativa: " + pedidos.size() + " pedidos en memoria";

    // ---------------------------------------------------------------
    // Programación reactiva
    // ---------------------------------------------------------------

    /** Todos los pedidos; el Consumer imprime un resumen por cada elemento emitido. */
    public Flux<Pedido> obtenerTodos() {
        return Flux.fromIterable(pedidos).doOnNext(mostrarResumen);
    }

    /** Solo pedidos APROBADOS con total >= 100. */
    public Flux<Pedido> obtenerAprobados() {
        return Flux.fromIterable(pedidos).filter(aprobadoConTotalMinimo);
    }

    /** Un pedido por id; Mono.empty() si no existe. */
    public Mono<Pedido> obtenerPorId(Long id) {
        Optional<Pedido> encontrado = pedidos.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst();
        return encontrado.map(Mono::just).orElse(Mono.empty());
    }

    /** Eventos progresivos (uno por segundo) sin bloquear ningún hilo. */
    public Flux<Pedido> obtenerEventos() {
        return Flux.fromIterable(pedidos)
                .delayElements(Duration.ofSeconds(1));
    }

    /** Mensaje de estado obtenido mediante el Supplier. */
    public Mono<String> obtenerEstado() {
        return Mono.fromSupplier(mensajeEstado);
    }

    // ---------------------------------------------------------------
    // Streams API (operación síncrona sobre la colección en memoria)
    // ---------------------------------------------------------------

    /**
     * Clientes con pedidos aprobados y total >= 100, en mayúsculas, sin duplicados
     * y ordenados alfabéticamente. La terminal es collect() (Collectors.toList()).
     */
    public List<String> obtenerClientesAprobados() {
        return pedidos.stream()                       // fuente
                .filter(aprobadoConTotalMinimo)       // intermedia: conserva pedidos que cumplen
                .map(clienteEnMayusculas)             // intermedia: Pedido -> nombre en mayúsculas
                .distinct()                           // intermedia: elimina duplicados
                .sorted(Comparator.naturalOrder())    // intermedia: orden alfabético
                .collect(java.util.stream.Collectors.toList()); // terminal
    }

    /** Cantidad de pedidos en la colección original (para verificar que no cambia). */
    public int cantidadPedidos() {
        return pedidos.size();
    }
}
