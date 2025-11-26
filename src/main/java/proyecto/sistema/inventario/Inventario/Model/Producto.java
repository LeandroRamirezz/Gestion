package proyecto.sistema.inventario.Inventario.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "descripcion", length = 50)
    private String descripcion;

    @Column(name = "stock", nullable = false, length = 6)
    private float stock;

    @Column(name = "precioCompra", nullable = false, length = 5)
    private float precioCompra;

    @Column(name = "precioVenta", nullable = false, length = 5)
    private float precioVenta;

    // Nuevo campo: Porcentaje de ganancia
    @Column(name = "porcentajeGanancia", nullable = false)
    private float porcentajeGanancia = 30.0f; // 30% por defecto

    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @ManyToOne
    @JoinColumn(name = "proveedor_id", nullable = false)
    private Proveedor proveedor;

    // ==================== MÉTODOS DE CÁLCULO ====================

    /**
     * Calcula el precio de venta basado en el precio de compra y el porcentaje de ganancia
     */
    public void calcularPrecioVentaPorPorcentaje() {
        if (precioCompra > 0 && porcentajeGanancia >= 0) {
            this.precioVenta = precioCompra * (1 + (porcentajeGanancia / 100));
        }
    }

    /**
     * Calcula el porcentaje de ganancia basado en precio de compra y venta
     */
    public void calcularPorcentajeGanancia() {
        if (precioCompra > 0 && precioVenta > precioCompra) {
            this.porcentajeGanancia = ((precioVenta - precioCompra) / precioCompra) * 100;
        } else if (precioVenta <= precioCompra) {
            this.porcentajeGanancia = 0;
        }
    }

    /**
     * Actualiza el precio de venta si el nuevo precio de compra es mayor
     * Mantiene el mismo porcentaje de ganancia
     */
    public void actualizarPrecioVentaSiNecesario(float nuevoPrecioCompra) {
        if (nuevoPrecioCompra > this.precioCompra) {
            this.precioCompra = nuevoPrecioCompra;
            calcularPrecioVentaPorPorcentaje();
        }
    }

    /**
     * Valida que el precio de venta no sea menor al precio de compra
     */
    public boolean validarPrecioVenta() {
        return this.precioVenta >= this.precioCompra;
    }

    /**
     * Obtiene la ganancia por unidad
     */
    public float obtenerGananciaPorUnidad() {
        return this.precioVenta - this.precioCompra;
    }
}
