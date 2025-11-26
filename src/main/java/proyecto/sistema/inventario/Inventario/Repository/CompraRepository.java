package proyecto.sistema.inventario.Inventario.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import proyecto.sistema.inventario.Inventario.Model.Compra;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CompraRepository extends JpaRepository<Compra, Integer> {

    // Buscar compras por proveedor
    Page<Compra> findByProveedorId(int proveedorId, Pageable pageable);

    // Buscar compras por estado
    Page<Compra> findByEstado(String estado, Pageable pageable);

    // Buscar compras por rango de fechas
    @Query("SELECT c FROM Compra c WHERE c.fecha BETWEEN :fechaInicio AND :fechaFin ORDER BY c.fecha DESC")
    Page<Compra> findByFechaBetween(@Param("fechaInicio") LocalDateTime fechaInicio,
                                    @Param("fechaFin") LocalDateTime fechaFin,
                                    Pageable pageable);

    // Obtener compras recientes
    List<Compra> findTop10ByOrderByFechaDesc();

    // Contar compras por estado
    long countByEstado(String estado);

    // Obtener total de compras recibidas
    @Query("SELECT SUM(c.total) FROM Compra c WHERE c.estado = 'RECIBIDA'")
    Double getTotalComprasRecibidas();

    // Compras por proveedor en un rango de fechas
    @Query("SELECT c FROM Compra c WHERE c.proveedor.id = :proveedorId AND c.fecha BETWEEN :fechaInicio AND :fechaFin")
    List<Compra> findByProveedorAndFechaBetween(@Param("proveedorId") int proveedorId,
                                                @Param("fechaInicio") LocalDateTime fechaInicio,
                                                @Param("fechaFin") LocalDateTime fechaFin);

    // Buscar por número de factura
    Compra findByNumeroFactura(String numeroFactura);

    // Compras del día
    @Query("SELECT c FROM Compra c WHERE DATE(c.fecha) = CURRENT_DATE ORDER BY c.fecha DESC")
    List<Compra> findComprasHoy();

    // Compras del mes actual
    @Query("SELECT c FROM Compra c WHERE YEAR(c.fecha) = YEAR(CURRENT_DATE) AND MONTH(c.fecha) = MONTH(CURRENT_DATE)")
    List<Compra> findComprasMesActual();
}