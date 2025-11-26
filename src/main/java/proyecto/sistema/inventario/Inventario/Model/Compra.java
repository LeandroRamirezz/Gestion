package proyecto.sistema.inventario.Inventario.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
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

    @Column(name = "estado", length = 20)
    private String estado; // PENDIENTE, RECIBIDA, CANCELADA

    @ManyToOne
    @JoinColumn(name = "proveedor_id", nullable = false)
    private Proveedor proveedor;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario; // Usuario que registró la compra

    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleCompra> detalles = new ArrayList<>();

    @Column(name = "observaciones", length = 255)
    private String observaciones;

    @Column(name = "numero_factura", length = 50)
    private String numeroFactura;

    // Método para calcular el total
    public void calcularTotal() {
        this.total = detalles.stream()
                .mapToDouble(DetalleCompra::getSubtotal)
                .sum();
    }

    // Método para agregar detalle
    public void agregarDetalle(DetalleCompra detalle) {
        detalles.add(detalle);
        detalle.setCompra(this);
        calcularTotal();
    }
}
