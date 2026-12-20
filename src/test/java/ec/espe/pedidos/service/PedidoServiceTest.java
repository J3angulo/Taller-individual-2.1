package ec.espe.pedidos.service;

import ec.espe.pedidos.model.Pedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PedidoServiceTest {

    private PedidoService service;

    @BeforeEach
    void setUp() {
        service = new PedidoService();
    }

    @Test
    @DisplayName("Filtra pedidos APROBADOS con total >= 100 (incluye el total exactamente igual a 100)")
    void obtenerAprobados_devuelveSoloAprobadosConTotalMayorOIgualA100() {
        // Arrange
        List<Long> idsEsperados = List.of(1L, 2L, 4L);

        // Act
        var resultado = service.obtenerAprobados().map(Pedido::getId);

        // Assert
        StepVerifier.create(resultado)
                .expectNextSequence(idsEsperados)
                .verifyComplete();
    }

    @Test
    @DisplayName("Excluye pedidos PENDIENTES del resultado filtrado")
    void obtenerAprobados_excluyePedidosPendientes() {
        // Arrange
        // (datos iniciales del servicio: ids 5 y 6 son PENDIENTE)

        // Act
        var resultado = service.obtenerAprobados().collectList();

        // Assert
        StepVerifier.create(resultado)
                .assertNext(lista -> assertThat(lista)
                        .allMatch(p -> Pedido.APROBADO.equals(p.getEstado()))
                        .extracting(Pedido::getId)
                        .doesNotContain(5L, 6L))
                .verifyComplete();
    }

    @Test
    @DisplayName("Clientes aprobados: mayúsculas, sin duplicados y en orden alfabético")
    void obtenerClientesAprobados_ordenaYEliminaDuplicados() {
        // Arrange
        int cantidadInicial = service.cantidadPedidos();

        // Act
        List<String> clientes = service.obtenerClientesAprobados();

        // Assert
        assertThat(clientes).containsExactly("ANA TORRES", "CARLOS MENDOZA");
        assertThat(service.cantidadPedidos()).isEqualTo(cantidadInicial);
    }

    @Test
    @DisplayName("Consultar un id inexistente emite Mono vacío (sin elementos ni error)")
    void obtenerPorId_inexistente_devuelveMonoVacio() {
        // Arrange
        Long idInexistente = 999L;

        // Act
        var resultado = service.obtenerPorId(idInexistente);

        // Assert
        StepVerifier.create(resultado)
                .expectNextCount(0)
                .verifyComplete();
    }

    @Test
    @DisplayName("El flujo de eventos emite los 6 pedidos con un segundo entre elementos (tiempo virtual)")
    void obtenerEventos_emiteSeisElementosProgresivamente() {
        // Arrange
        Duration pausa = Duration.ofSeconds(1);

        // Act + Assert (reloj virtual: no espera segundos reales)
        StepVerifier.withVirtualTime(() -> service.obtenerEventos())
                .expectSubscription()
                .expectNoEvent(pausa.minusMillis(1))
                .thenAwait(pausa)
                .expectNextCount(1)
                .thenAwait(pausa.multipliedBy(5))
                .expectNextCount(5)
                .verifyComplete();
    }
}
