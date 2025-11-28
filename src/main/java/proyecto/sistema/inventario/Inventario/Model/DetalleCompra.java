// src/main/java/proyecto/sistema/inventario/Inventario/Model/DetalleCompra.java
package proyecto.sistema.inventario.Inventario.Model;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "detalle_compra")
public class DetalleCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "compra_id", nullable = false)
    private Compra compra;

    @ManyToOne
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(name = "cantidad", nullable = false)
    private int cantidad;

    @Column(name = "precio_unitario", nullable = false)
    private double precioUnitario;

    @Column(name = "subtotal", nullable = false)
    private double subtotal;

    // Constructor por defecto
    public DetalleCompra() {}

    // Constructor privado para Builder
    private DetalleCompra(Producto producto, int cantidad, double precioUnitario) {
        this.setProducto(producto);
        this.setCantidad(cantidad);
        this.setPrecioUnitario(precioUnitario);
        this.calcularSubtotal();
    }

    // Getters
    public int getId() { return id; }
    public Compra getCompra() { return compra; }
    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public double getSubtotal() { return subtotal; }

    // Setters
    public void setId(int id) { this.id = id; }

    public void setCompra(Compra compra) {
        this.compra = compra;
    }

    public void setProducto(Producto producto) {
        this.producto = Objects.requireNonNull(producto, "El producto no puede ser nulo");
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }
        this.cantidad = cantidad;
    }

    public void setPrecioUnitario(double precioUnitario) {
        if (precioUnitario < 0) {
            throw new IllegalArgumentException("El precio unitario no puede ser negativo");
        }
        this.precioUnitario = precioUnitario;
    }

    private void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    // Método de negocio
    public void calcularSubtotal() {
        this.subtotal = this.cantidad * this.precioUnitario;
    }

    // Builder Pattern
    public static class Builder {
        private Producto producto;
        private int cantidad;
        private double precioUnitario;

        public Builder producto(Producto producto) {
            this.producto = producto;
            return this;
        }

        public Builder cantidad(int cantidad) {
            this.cantidad = cantidad;
            return this;
        }

        public Builder precioUnitario(double precioUnitario) {
            this.precioUnitario = precioUnitario;
            return this;
        }

        public DetalleCompra build() {
            return new DetalleCompra(producto, cantidad, precioUnitario);
        }
    }

    @Override
    public String toString() {
        return String.format("DetalleCompra{producto=%s, cantidad=%d, subtotal=%.2f}",
                producto != null ? producto.getNombre() : "null", cantidad, subtotal);
    }
}