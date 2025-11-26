package proyecto.sistema.inventario.Inventario.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import proyecto.sistema.inventario.Inventario.Model.DetalleVenta;

import java.util.List;

@Repository
public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Integer> {

    // Buscar detalles por venta
    List<DetalleVenta> findByVentaId(int ventaId);

    // Productos más vendidos
    @Query("SELECT d.producto.nombre, SUM(d.cantidad) as total " +
            "FROM DetalleVenta d " +
            "GROUP BY d.producto.id, d.producto.nombre " +
            "ORDER BY total DESC")
    List<Object[]> findProductosMasVendidos();
}