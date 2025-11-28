package proyecto.sistema.inventario.Inventario.factory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import proyecto.sistema.inventario.Inventario.Model.*;
import proyecto.sistema.inventario.Inventario.dto.CompraRequest;
import proyecto.sistema.inventario.Inventario.dto.DetalleCompraRequest;
import proyecto.sistema.inventario.Inventario.enums.EstadoCompra;
import proyecto.sistema.inventario.Inventario.service.ProductoServices;
import proyecto.sistema.inventario.Inventario.service.ProveedorServices;
import proyecto.sistema.inventario.Inventario.service.UsuarioServices;

import java.time.LocalDateTime;

@Component
public class CompraFactory {

    @Autowired
    private ProveedorServices proveedorService;

    @Autowired
    private UsuarioServices usuarioService;

    @Autowired
    private ProductoServices productoService;

    public Compra crearCompra(CompraRequest request, String emailUsuario) {
        Usuario usuario = usuarioService.obtenerPorEmail(emailUsuario);
        Proveedor proveedor = proveedorService.obtenerProveedorPorId(request.getProveedorId());

        Compra.Builder builder = new Compra.Builder()
                .fecha(LocalDateTime.now())
                .proveedor(proveedor)
                .usuario(usuario)
                .numeroFactura(request.getNumeroFactura())
                .observaciones(request.getObservaciones())
                .estado(EstadoCompra.PENDIENTE);

        for (DetalleCompraRequest detalleReq : request.getDetalles()) {
            Producto producto = productoService.obtenerPorId(detalleReq.getProductoId());

            DetalleCompra detalle = new DetalleCompra.Builder()
                    .producto(producto)
                    .cantidad(detalleReq.getCantidad())
                    .precioUnitario(detalleReq.getPrecioUnitario())
                    .build();

            builder.agregarDetalle(detalle);
        }

        return builder.build();
    }
}