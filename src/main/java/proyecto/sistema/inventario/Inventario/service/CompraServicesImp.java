package proyecto.sistema.inventario.Inventario.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import proyecto.sistema.inventario.Inventario.Model.*;
import proyecto.sistema.inventario.Inventario.Repository.*;
import proyecto.sistema.inventario.Inventario.dto.CompraRequest;
import proyecto.sistema.inventario.Inventario.dto.DetalleCompraRequest;
import proyecto.sistema.inventario.Inventario.enums.EstadoCompra;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CompraServicesImp implements CompraServices {

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private DetalleCompraRepository detalleCompraRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ProveedorRepository proveedorRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public Compra crearCompra(CompraRequest compraRequest, String emailUsuario) throws Exception {
        // Buscar usuario
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario);
        if (usuario == null) {
            throw new Exception("Usuario no encontrado");
        }

        // Buscar proveedor
        Proveedor proveedor = proveedorRepository.findById(compraRequest.getProveedorId())
                .orElseThrow(() -> new Exception("Proveedor no encontrado"));

        Compra compra = new Compra.Builder()
                .fecha(LocalDateTime.now())
                .proveedor(proveedor)
                .usuario(usuario)
                .numeroFactura(compraRequest.getNumeroFactura())
                .observaciones(compraRequest.getObservaciones())
                .estado(EstadoCompra.PENDIENTE)
                .build(); // Nota: el build() original valida que haya detalles, lo cual podría dar error si los agregas después.

        // Procesar detalles
        for (DetalleCompraRequest detalleRequest : compraRequest.getDetalles()) {
            Producto producto = productoRepository.findById(detalleRequest.getProductoId())
                    .orElseThrow(() -> new Exception("Producto no encontrado: " + detalleRequest.getProductoId()));

            DetalleCompra detalle = new DetalleCompra();
            detalle.setProducto(producto);
            detalle.setCantidad(detalleRequest.getCantidad());
            detalle.setPrecioUnitario(detalleRequest.getPrecioUnitario());
            detalle.calcularSubtotal();

            compra.agregarDetalle(detalle);
        }

        compra.calcularTotal();
        return compraRepository.save(compra);
    }

    @Override
    public Page<Compra> listarCompras(Pageable pageable) {
        return compraRepository.findAll(pageable);
    }

    @Override
    public Compra obtenerCompraPorId(int id) {
        return compraRepository.findById(id).orElseThrow();
    }

    @Override
    public Page<Compra> buscarComprasPorProveedor(int proveedorId, Pageable pageable) {
        return compraRepository.findByProveedorId(proveedorId, pageable);
    }

    @Override
    public Page<Compra> buscarComprasPorEstado(String estado, Pageable pageable) {
        return compraRepository.findByEstado(estado, pageable);
    }

    @Override
    public Page<Compra> buscarComprasPorFecha(LocalDateTime inicio, LocalDateTime fin, Pageable pageable) {
        return compraRepository.findByFechaBetween(inicio, fin, pageable);
    }

    @Override
    @Transactional
    public Compra recibirCompra(int id) throws Exception {
        Compra compra = obtenerCompraPorId(id);

        if ("RECIBIDA".equals(compra.getEstado())) {
            throw new Exception("La compra ya fue recibida");
        }

        if ("CANCELADA".equals(compra.getEstado())) {
            throw new Exception("No se puede recibir una compra cancelada");
        }

        // Actualizar stock y precios de productos
        for (DetalleCompra detalle : compra.getDetalles()) {
            Producto producto = detalle.getProducto();

            // Actualizar stock
            producto.setStock(producto.getStock() + detalle.getCantidad());

            // ===== LÓGICA DE ACTUALIZACIÓN DE PRECIOS =====
            float nuevoPrecioCompra = (float) detalle.getPrecioUnitario();

            // Si el nuevo precio de compra es mayor, actualizar precio de venta
            if (nuevoPrecioCompra > producto.getPrecioCompra()) {
                producto.setPrecioCompra(nuevoPrecioCompra);

                // Recalcular precio de venta manteniendo el mismo porcentaje de ganancia
                producto.calcularPrecioVentaPorPorcentaje();

                System.out.println("🔄 Producto actualizado: " + producto.getNombre());
                System.out.println("   - Nuevo precio compra: $" + nuevoPrecioCompra);
                System.out.println("   - Nuevo precio venta: $" + producto.getPrecioVenta());
                System.out.println("   - Porcentaje ganancia: " + producto.getPorcentajeGanancia() + "%");
            } else {
                // Si el precio de compra es igual o menor, solo actualizar si es diferente
                if (nuevoPrecioCompra != producto.getPrecioCompra()) {
                    producto.setPrecioCompra(nuevoPrecioCompra);
                }
            }

            productoRepository.save(producto);
        }

        compra.setEstado("RECIBIDA");
        return compraRepository.save(compra);
    }

    @Override
    @Transactional
    public Compra cancelarCompra(int id) throws Exception {
        Compra compra = obtenerCompraPorId(id);

        if ("CANCELADA".equals(compra.getEstado())) {
            throw new Exception("La compra ya está cancelada");
        }

        if ("RECIBIDA".equals(compra.getEstado())) {
            throw new Exception("No se puede cancelar una compra que ya fue recibida");
        }

        compra.setEstado("CANCELADA");
        return compraRepository.save(compra);
    }

    @Override
    public long contarCompras() {
        return compraRepository.count();
    }

    @Override
    public Double obtenerTotalCompras() {
        Double total = compraRepository.getTotalComprasRecibidas();
        return total != null ? total : 0.0;
    }

    @Override
    public List<Compra> obtenerComprasRecientes() {
        return compraRepository.findTop10ByOrderByFechaDesc();
    }

    @Override
    public List<Compra> obtenerComprasHoy() {
        return compraRepository.findComprasHoy();
    }

    @Override
    public List<Compra> obtenerComprasMesActual() {
        return compraRepository.findComprasMesActual();
    }
}