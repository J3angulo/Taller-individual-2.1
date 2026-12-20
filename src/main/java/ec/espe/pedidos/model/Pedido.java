package ec.espe.pedidos.model;

import java.util.Objects;

/**
 * Modelo de dominio de un pedido. Estados permitidos: APROBADO y PENDIENTE.
 */
public class Pedido {

    public static final String APROBADO = "APROBADO";
    public static final String PENDIENTE = "PENDIENTE";

    private Long id;
    private String cliente;
    private double total;
    private String estado;

    public Pedido() {
    }

    public Pedido(Long id, String cliente, double total, String estado) {
        this.id = id;
        this.cliente = cliente;
        this.total = total;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pedido pedido)) return false;
        return Double.compare(pedido.total, total) == 0
                && Objects.equals(id, pedido.id)
                && Objects.equals(cliente, pedido.cliente)
                && Objects.equals(estado, pedido.estado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, cliente, total, estado);
    }

    @Override
    public String toString() {
        return "Pedido{id=" + id + ", cliente='" + cliente + "', total=" + total + ", estado='" + estado + "'}";
    }
}
