package proyecto.sistema.inventario.Inventario.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import proyecto.sistema.inventario.Inventario.Model.DetalleCompra;

import java.util.List;

@Repository
public interface DetalleCompraRepository extends JpaRepository<DetalleCompra, Integer> {

    // Buscar detalles por compra
    List<DetalleCompra> findByCompraId(int compraId);

    // Productos más comprados
    @Query("SELECT d.producto.nombre, SUM(d.cantidad) as total " +
            "FROM DetalleCompra d " +
            "GROUP BY d.producto.id, d.producto.nombre " +
            "ORDER BY total DESC")
    List<Object[]> findProductosMasComprados();

    // Total gastado por producto
    @Query("SELECT d.producto.nombre, SUM(d.subtotal) as total " +
            "FROM DetalleCompra d " +
            "WHERE d.compra.estado = 'RECIBIDA' " +
            "GROUP BY d.producto.id, d.producto.nombre " +
            "ORDER BY total DESC")
    List<Object[]> findGastoPorProducto();
}