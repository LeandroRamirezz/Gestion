package proyecto.sistema.inventario.Inventario.service.validation;

import org.springframework.stereotype.Service;
import proyecto.sistema.inventario.Inventario.Model.Producto;
import proyecto.sistema.inventario.Inventario.exception.PrecioInvalidoException;
import proyecto.sistema.inventario.Inventario.exception.StockInsuficienteException;
import proyecto.sistema.inventario.Inventario.exception.ValidationException;

@Service
public class ProductoValidacionService {

    public void validarProducto(Producto producto) {
        if (producto == null) {
            throw new ValidationException("El producto no puede ser nulo");
        }

        validarNombre(producto.getNombre());
        validarPrecios(producto);
        validarStock(producto.getStock());
        validarCategoria(producto);
        validarProveedor(producto);
    }

    public void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidationException("El nombre del producto no puede estar vacío");
        }
        if (nombre.length() > 50) {
            throw new ValidationException("El nombre del producto no puede exceder 50 caracteres");
        }
    }

    public void validarPrecios(Producto producto) {
        if (producto.getPrecioCompra() < 0) {
            throw new PrecioInvalidoException("El precio de compra no puede ser negativo");
        }

        if (producto.getPrecioVenta() < 0) {
            throw new PrecioInvalidoException("El precio de venta no puede ser negativo");
        }

        if (producto.getPrecioVenta() < producto.getPrecioCompra()) {
            throw new PrecioInvalidoException(
                    String.format("El precio de venta (%.2f) no puede ser menor al precio de compra (%.2f)",
                            producto.getPrecioVenta(), producto.getPrecioCompra())
            );
        }
    }

    public void validarStock(float stock) {
        if (stock < 0) {
            throw new ValidationException("El stock no puede ser negativo");
        }
    }

    public void validarStockDisponible(Producto producto, int cantidadRequerida) {
        if (!producto.tieneStockSuficiente(cantidadRequerida)) {
            throw new StockInsuficienteException(producto.getStock(), cantidadRequerida);
        }
    }

    public void validarCategoria(Producto producto) {
        if (producto.getCategoria() == null) {
            throw new ValidationException("El producto debe tener una categoría");
        }
    }

    public void validarProveedor(Producto producto) {
        if (producto.getProveedor() == null) {
            throw new ValidationException("El producto debe tener un proveedor");
        }
    }
}