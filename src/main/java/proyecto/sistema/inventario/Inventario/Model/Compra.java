// src/main/java/proyecto/sistema/inventario/Inventario/Model/Compra.java
package proyecto.sistema.inventario.Inventario.Model;

import jakarta.persistence.*;
import proyecto.sistema.inventario.Inventario.enums.EstadoCompra;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "compra")
public class Compra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "total", nullable = false)
    private double total;

    @Column(name = "estado", length = 20, nullable = false)
    @Enumerated(EnumType.STRING)
    private EstadoCompra estado;

    @ManyToOne
    @JoinColumn(name = "proveedor_id", nullable = false)
    private Proveedor proveedor;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleCompra> detalles = new ArrayList<>();

    @Column(name = "observaciones", length = 255)
    private String observaciones;

    @Column(name = "numero_factura", length = 50)
    private String numeroFactura;

    // Constructor privado para usar Builder
    private Compra() {
        this.fecha = LocalDateTime.now();
        this.estado = EstadoCompra.PENDIENTE;
    }

    // Getters
    public int getId() { return id; }
    public LocalDateTime getFecha() { return fecha; }
    public double getTotal() { return total; }
    public EstadoCompra getEstado() { return estado; }
    public String getEstadoString() { return estado != null ? estado.name() : null; }
    public Proveedor getProveedor() { return proveedor; }
    public Usuario getUsuario() { return usuario; }
    public List<DetalleCompra> getDetalles() { return Collections.unmodifiableList(detalles); }
    public String getObservaciones() { return observaciones; }
    public String getNumeroFactura() { return numeroFactura; }

    // Setters básicos
    public void setId(int id) { this.id = id; }

    private void setFecha(LocalDateTime fecha) {
        this.fecha = Objects.requireNonNull(fecha, "La fecha no puede ser nula");
    }

    private void setTotal(double total) {
        if (total < 0) {
            throw new IllegalArgumentException("El total no puede ser negativo");
        }
        this.total = total;
    }

    public void setEstado(String estado) {
        this.estado = EstadoCompra.fromString(estado);
    }

    private void setEstado(EstadoCompra estado) {
        this.estado = Objects.requireNonNull(estado, "El estado no puede ser nulo");
    }

    private void setProveedor(Proveedor proveedor) {
        this.proveedor = Objects.requireNonNull(proveedor, "El proveedor no puede ser nulo");
    }

    private void setUsuario(Usuario usuario) {
        this.usuario = Objects.requireNonNull(usuario, "El usuario no puede ser nulo");
    }

    private void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    private void setNumeroFactura(String numeroFactura) {
        this.numeroFactura = numeroFactura;
    }

    // Métodos de negocio
    public void calcularTotal() {
        this.total = detalles.stream()
                .mapToDouble(DetalleCompra::getSubtotal)
                .sum();
    }

    public void agregarDetalle(DetalleCompra detalle) {
        Objects.requireNonNull(detalle, "El detalle no puede ser nulo");
        detalles.add(detalle);
        detalle.setCompra(this);
        calcularTotal();
    }

    public void recibir() {
        if (!estado.puedeSerRecibida()) {
            throw new IllegalStateException("La compra no puede ser recibida en estado: " + estado);
        }
        this.estado = EstadoCompra.RECIBIDA;
    }

    public void cancelar() {
        if (!estado.puedeSerCancelada()) {
            throw new IllegalStateException("La compra no puede ser cancelada en estado: " + estado);
        }
        this.estado = EstadoCompra.CANCELADA;
    }

    public boolean esPendiente() {
        return estado.esPendiente();
    }

    public boolean esRecibida() {
        return estado.esRecibida();
    }

    public boolean esCancelada() {
        return estado.esCancelada();
    }

    // Builder Pattern
    public static class Builder {
        private Compra compra = new Compra();

        public Builder fecha(LocalDateTime fecha) {
            compra.setFecha(fecha);
            return this;
        }

        public Builder proveedor(Proveedor proveedor) {
            compra.setProveedor(proveedor);
            return this;
        }

        public Builder usuario(Usuario usuario) {
            compra.setUsuario(usuario);
            return this;
        }

        public Builder numeroFactura(String numeroFactura) {
            compra.setNumeroFactura(numeroFactura);
            return this;
        }

        public Builder observaciones(String observaciones) {
            compra.setObservaciones(observaciones);
            return this;
        }

        public Builder estado(EstadoCompra estado) {
            compra.setEstado(estado);
            return this;
        }

        public Builder agregarDetalle(DetalleCompra detalle) {
            compra.agregarDetalle(detalle);
            return this;
        }

        public Compra build() {
            validar();
            compra.calcularTotal();
            return compra;
        }

        private void validar() {
            if (compra.proveedor == null) {
                throw new IllegalStateException("La compra debe tener un proveedor");
            }
            if (compra.usuario == null) {
                throw new IllegalStateException("La compra debe tener un usuario");
            }
            if (compra.detalles.isEmpty()) {
                throw new IllegalStateException("La compra debe tener al menos un detalle");
            }
            if (compra.fecha == null) {
                compra.fecha = LocalDateTime.now();
            }
            if (compra.estado == null) {
                compra.estado = EstadoCompra.PENDIENTE;
            }
        }
    }

    @Override
    public String toString() {
        return String.format("Compra{id=%d, proveedor=%s, total=%.2f, estado=%s}",
                id, proveedor != null ? proveedor.getNombre() : "null", total, estado);
    }
}