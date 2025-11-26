package proyecto.sistema.inventario.Inventario.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import proyecto.sistema.inventario.Inventario.Model.*;
import proyecto.sistema.inventario.Inventario.Repository.*;
import proyecto.sistema.inventario.Inventario.dto.DetalleVentaRequest;
import proyecto.sistema.inventario.Inventario.dto.VentaRequest;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VentaServicesImp implements VentaServices {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public Venta crearVenta(VentaRequest ventaRequest, String emailUsuario) throws Exception {
        // Buscar usuario
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario);
        if (usuario == null) {
            throw new Exception("Usuario no encontrado");
        }

        // Crear venta
        Venta venta = new Venta();
        venta.setFecha(LocalDateTime.now());
        venta.setCliente(ventaRequest.getCliente());
        venta.setObservaciones(ventaRequest.getObservaciones());
        venta.setEstado("COMPLETADA");
        venta.setUsuario(usuario);

        // Procesar detalles
        for (DetalleVentaRequest detalleRequest : ventaRequest.getDetalles()) {
            Producto producto = productoRepository.findById(detalleRequest.getProductoId())
                    .orElseThrow(() -> new Exception("Producto no encontrado: " + detalleRequest.getProductoId()));

            // Validar stock
            if (producto.getStock() < detalleRequest.getCantidad()) {
                throw new Exception("Stock insuficiente para: " + producto.getNombre() +
                        ". Stock disponible: " + producto.getStock());
            }

            // Crear detalle
            DetalleVenta detalle = new DetalleVenta();
            detalle.setProducto(producto);
            detalle.setCantidad(detalleRequest.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecioVenta());
            detalle.calcularSubtotal();

            venta.agregarDetalle(detalle);

            // Actualizar stock
            producto.setStock(producto.getStock() - detalleRequest.getCantidad());
            productoRepository.save(producto);
        }

        venta.calcularTotal();
        return ventaRepository.save(venta);
    }

    @Override
    public Page<Venta> listarVentas(Pageable pageable) {
        return ventaRepository.findAll(pageable);
    }

    @Override
    public Venta obtenerVentaPorId(int id) {
        return ventaRepository.findById(id).orElseThrow();
    }

    @Override
    public Page<Venta> buscarVentasPorCliente(String cliente, Pageable pageable) {
        return ventaRepository.findByClienteContainingIgnoreCase(cliente, pageable);
    }

    @Override
    public Page<Venta> buscarVentasPorEstado(String estado, Pageable pageable) {
        return ventaRepository.findByEstado(estado, pageable);
    }

    @Override
    public Page<Venta> buscarVentasPorFecha(LocalDateTime inicio, LocalDateTime fin, Pageable pageable) {
        return ventaRepository.findByFechaBetween(inicio, fin, pageable);
    }

    @Override
    @Transactional
    public Venta cancelarVenta(int id) throws Exception {
        Venta venta = obtenerVentaPorId(id);

        if ("CANCELADA".equals(venta.getEstado())) {
            throw new Exception("La venta ya está cancelada");
        }

        // Devolver stock
        for (DetalleVenta detalle : venta.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() + detalle.getCantidad());
            productoRepository.save(producto);
        }

        venta.setEstado("CANCELADA");
        return ventaRepository.save(venta);
    }

    @Override
    public long contarVentas() {
        return ventaRepository.count();
    }

    @Override
    public Double obtenerTotalVentas() {
        Double total = ventaRepository.getTotalVentasCompletadas();
        return total != null ? total : 0.0;
    }

    @Override
    public List<Venta> obtenerVentasRecientes() {
        return ventaRepository.findTop10ByOrderByFechaDesc();
    }
}