package proyecto.sistema.inventario.Inventario.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import proyecto.sistema.inventario.Inventario.Model.Venta;
import proyecto.sistema.inventario.Inventario.dto.VentaRequest;

import java.time.LocalDateTime;
import java.util.List;

public interface VentaServices {

    // Crear venta
    Venta crearVenta(VentaRequest ventaRequest, String emailUsuario) throws Exception;

    // Listar ventas
    Page<Venta> listarVentas(Pageable pageable);

    // Obtener venta por ID
    Venta obtenerVentaPorId(int id);

    // Buscar ventas por cliente
    Page<Venta> buscarVentasPorCliente(String cliente, Pageable pageable);

    // Buscar ventas por estado
    Page<Venta> buscarVentasPorEstado(String estado, Pageable pageable);

    // Buscar ventas por rango de fechas
    Page<Venta> buscarVentasPorFecha(LocalDateTime inicio, LocalDateTime fin, Pageable pageable);

    // Cancelar venta
    Venta cancelarVenta(int id) throws Exception;

    // Contar ventas totales
    long contarVentas();

    // Obtener total de ventas completadas
    Double obtenerTotalVentas();

    // Obtener ventas recientes
    List<Venta> obtenerVentasRecientes();
}