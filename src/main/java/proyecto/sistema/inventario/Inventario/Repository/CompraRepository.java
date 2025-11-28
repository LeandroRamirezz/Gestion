package proyecto.sistema.inventario.Inventario.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import proyecto.sistema.inventario.Inventario.Model.Compra;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CompraRepository extends JpaRepository<Compra, Integer> {

    // --- Métodos generados automáticamente por Spring Data JPA ---

    // Para: buscarComprasPorProveedor
    Page<Compra> findByProveedorId(int proveedorId, Pageable pageable);

    // Para: buscarComprasPorEstado
    Page<Compra> findByEstado(String estado, Pageable pageable);

    // Para: buscarComprasPorFecha
    Page<Compra> findByFechaBetween(LocalDateTime inicio, LocalDateTime fin, Pageable pageable);

    // Para: obtenerComprasRecientes (Spring entiende Top10...OrderBy...)
    List<Compra> findTop10ByOrderByFechaDesc();


    // --- Consultas Personalizadas (JPQL) que faltaban ---

    // Para: obtenerTotalCompras (Suma el total solo de las recibidas)
    @Query("SELECT SUM(c.total) FROM Compra c WHERE c.estado = 'RECIBIDA'")
    Double getTotalComprasRecibidas();

    // Para: obtenerComprasHoy
    // Compara la fecha de la compra con la fecha actual del sistema
    @Query("SELECT c FROM Compra c WHERE FUNCTION('DATE', c.fecha) = CURRENT_DATE")
    List<Compra> findComprasHoy();

    // Para: obtenerComprasMesActual
    // Filtra por el mes y año actuales
    @Query("SELECT c FROM Compra c WHERE FUNCTION('MONTH', c.fecha) = FUNCTION('MONTH', CURRENT_DATE) AND FUNCTION('YEAR', c.fecha) = FUNCTION('YEAR', CURRENT_DATE)")
    List<Compra> findComprasMesActual();
}