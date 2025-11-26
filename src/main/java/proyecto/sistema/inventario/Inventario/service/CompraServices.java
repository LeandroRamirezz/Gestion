package proyecto.sistema.inventario.Inventario.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import proyecto.sistema.inventario.Inventario.Model.Compra;
import proyecto.sistema.inventario.Inventario.dto.CompraRequest;

import java.time.LocalDateTime;
import java.util.List;

public interface CompraServices {

    // Crear compra
    Compra crearCompra(CompraRequest compraRequest, String emailUsuario) throws Exception;

    // Listar compras
    Page<Compra> listarCompras(Pageable pageable);

    // Obtener compra por ID
    Compra obtenerCompraPorId(int id);

    // Buscar compras por proveedor
    Page<Compra> buscarComprasPorProveedor(int proveedorId, Pageable pageable);

    // Buscar compras por estado
    Page<Compra> buscarComprasPorEstado(String estado, Pageable pageable);

    // Buscar compras por rango de fechas
    Page<Compra> buscarComprasPorFecha(LocalDateTime inicio, LocalDateTime fin, Pageable pageable);

    // Recibir compra (actualiza stock)
    Compra recibirCompra(int id) throws Exception;

    // Cancelar compra
    Compra cancelarCompra(int id) throws Exception;

    // Contar compras totales
    long contarCompras();

    // Obtener total de compras recibidas
    Double obtenerTotalCompras();

    // Obtener compras recientes
    List<Compra> obtenerComprasRecientes();

    // Compras del día
    List<Compra> obtenerComprasHoy();

    // Compras del mes
    List<Compra> obtenerComprasMesActual();
}