package ec.espe.pedidos.controller;

import ec.espe.pedidos.model.Pedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PedidoControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    @DisplayName("GET /api/pedidos/aprobados responde 200 con los 3 pedidos que cumplen el criterio")
    void aprobados_devuelve200YPedidosEsperados() {
        webTestClient.get().uri("/api/pedidos/aprobados")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(Pedido.class)
                .hasSize(3)
                .value(lista -> {
                    assertThat(lista).extracting(Pedido::getId).containsExactly(1L, 2L, 4L);
                    assertThat(lista).allMatch(p -> "APROBADO".equals(p.getEstado()) && p.getTotal() >= 100);
                });
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} responde 404 cuando el pedido no existe")
    void porId_inexistente_devuelve404() {
        webTestClient.get().uri("/api/pedidos/999")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} responde 200 y el pedido cuando existe")
    void porId_existente_devuelve200() {
        webTestClient.get().uri("/api/pedidos/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Pedido.class)
                .value(p -> {
                    assertThat(p.getId()).isEqualTo(1L);
                    assertThat(p.getCliente()).isEqualTo("Carlos Mendoza");
                });
    }
}
