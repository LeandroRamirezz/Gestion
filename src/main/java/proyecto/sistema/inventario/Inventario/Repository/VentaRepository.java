package proyecto.sistema.inventario.Inventario.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import proyecto.sistema.inventario.Inventario.Model.Venta;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Integer> {

    // Buscar ventas por cliente
    Page<Venta> findByClienteContainingIgnoreCase(String cliente, Pageable pageable);

    // Buscar ventas por estado
    Page<Venta> findByEstado(String estado, Pageable pageable);

    // Buscar ventas por rango de fechas
    @Query("SELECT v FROM Venta v WHERE v.fecha BETWEEN :fechaInicio AND :fechaFin ORDER BY v.fecha DESC")
    Page<Venta> findByFechaBetween(@Param("fechaInicio") LocalDateTime fechaInicio,
                                   @Param("fechaFin") LocalDateTime fechaFin,
                                   Pageable pageable);

    // Obtener ventas recientes
    List<Venta> findTop10ByOrderByFechaDesc();

    // Contar ventas por estado
    long countByEstado(String estado);

    // Obtener total de ventas
    @Query("SELECT SUM(v.total) FROM Venta v WHERE v.estado = 'COMPLETADA'")
    Double getTotalVentasCompletadas();
}