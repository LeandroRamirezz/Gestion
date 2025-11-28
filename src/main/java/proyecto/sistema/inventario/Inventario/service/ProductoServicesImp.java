package proyecto.sistema.inventario.Inventario.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import proyecto.sistema.inventario.Inventario.Model.Producto;
import proyecto.sistema.inventario.Inventario.Repository.ProductoRepository;
import proyecto.sistema.inventario.Inventario.exception.EntityNotFoundException;
import proyecto.sistema.inventario.Inventario.service.ProductoServices;
import proyecto.sistema.inventario.Inventario.service.validation.ProductoValidacionService;
import proyecto.sistema.inventario.Inventario.service.calculation.ProductoCalculoService;

import java.util.List;

@Service
@Transactional
public class ProductoServicesImp implements ProductoServices {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ProductoValidacionService validacionService;

    @Autowired
    private ProductoCalculoService calculoService;

    @Override
    public Producto guardar(Producto producto) {
        validacionService.validarProducto(producto);
        return productoRepository.save(producto);
    }

    @Override
    public Producto obtenerPorId(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto", id));
    }

    @Override
    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    @Override
    public void eliminar(Integer id) {
        Producto producto = obtenerPorId(id);
        try {
            productoRepository.delete(producto);
            productoRepository.flush(); // <--- ESTA LÍNEA ES LA CLAVE
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            // Ahora sí se captura el error aquí
            throw new IllegalStateException(
                    "No se puede eliminar el producto porque tiene historial de movimientos."
            );
        }
    }
    @Override
    public Page<Producto> listarPaginado(Pageable pageable) {
        return productoRepository.findAll(pageable);
    }

    @Override
    public long contar() {
        return productoRepository.count();
    }

    @Override
    public Page<Producto> buscarPorNombre(String nombre, Pageable pageable) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre, pageable);
    }

    @Override
    public void validarStock(int productoId, int cantidadRequerida) {
        Producto producto = obtenerPorId(productoId);
        validacionService.validarStockDisponible(producto, cantidadRequerida);
    }
    // En ProductoServicesImp.java

    @Override
    public List<Producto> listarPorProveedor(int proveedorId) {
        // Asegúrate de tener este método en tu repositorio como vimos en el paso anterior
        return productoRepository.findByProveedorId(proveedorId);
    }

    @Override
    public void reducirStock(int productoId, int cantidad) {
        Producto producto = obtenerPorId(productoId);
        validacionService.validarStockDisponible(producto, cantidad);
        producto.reducirStock(cantidad);
        productoRepository.save(producto);
    }

    @Override
    public void incrementarStock(int productoId, int cantidad) {
        Producto producto = obtenerPorId(productoId);
        producto.incrementarStock(cantidad);
        productoRepository.save(producto);
    }

    @Override
    public Producto actualizar(Producto producto) {
        Producto existente = obtenerPorId(producto.getId());

        // Actualizar campos
        existente.setNombre(producto.getNombre());
        existente.setDescripcion(producto.getDescripcion());
        existente.setStock(producto.getStock());
        existente.setPrecioCompra(producto.getPrecioCompra());
        existente.setPrecioVenta(producto.getPrecioVenta());
        existente.setPorcentajeGanancia(producto.getPorcentajeGanancia());
        existente.setCategoria(producto.getCategoria());
        existente.setProveedor(producto.getProveedor());

        validacionService.validarProducto(existente);

        return productoRepository.save(existente);
    }
}