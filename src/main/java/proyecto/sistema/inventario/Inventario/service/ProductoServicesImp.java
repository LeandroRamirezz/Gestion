package proyecto.sistema.inventario.Inventario.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import proyecto.sistema.inventario.Inventario.Model.Producto;
import proyecto.sistema.inventario.Inventario.Repository.ProductoRepository;

import java.util.List;

@Service
public class ProductoServicesImp implements ProductoServices {

    @Autowired
    public ProductoRepository productoRepository;

    @Override
    public Page<Producto> listarProductos(Pageable pageable) {
        return productoRepository.findAll(pageable);
    }

    @Override
    public List<Producto> listarTodosProductos() {
        return productoRepository.findAll();
    }

    @Override
    public Producto obtenerProductoPorId(int id) {
        return productoRepository.findById(id).get();
    }

    @Override
    public Producto guardarProducto(Producto producto) {
        // Validar que el precio de venta no sea menor al de compra
        if (!producto.validarPrecioVenta()) {
            throw new RuntimeException("El precio de venta no puede ser menor al precio de compra");
        }

        // Calcular porcentaje de ganancia antes de guardar
        producto.calcularPorcentajeGanancia();

        return productoRepository.save(producto);
    }

    @Override
    public Producto actualizarProducto(Producto producto) {
        // Validar que el precio de venta no sea menor al de compra
        if (!producto.validarPrecioVenta()) {
            throw new RuntimeException("El precio de venta no puede ser menor al precio de compra");
        }

        // Calcular porcentaje de ganancia antes de actualizar
        producto.calcularPorcentajeGanancia();

        return productoRepository.save(producto);
    }

    @Override
    public void eliminarProductoPorId(int id) {
        try {
            productoRepository.deleteById(id);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new RuntimeException("No se puede eliminar el producto porque está asociado a una venta existente.");
        }
    }

    @Override
    public long countProductos() {
        return productoRepository.count();
    }

    @Override
    public Page<Producto> buscarProductoPorNombre(String nombre, Pageable pageable) {
        Page<Producto> productos = productoRepository.findByNombreContainingIgnoreCase(nombre, pageable);
        return productos;
    }
}