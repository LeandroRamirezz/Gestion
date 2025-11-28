package proyecto.sistema.inventario.Inventario.service;

import proyecto.sistema.inventario.Inventario.Model.Producto;
import proyecto.sistema.inventario.Inventario.service.base.BusquedaService;
import proyecto.sistema.inventario.Inventario.service.base.CrudService;

import java.util.List;

public interface ProductoServices extends CrudService<Producto, Integer>,
        BusquedaService<Producto> {

    void validarStock(int productoId, int cantidadRequerida);
    void reducirStock(int productoId, int cantidad);
    void incrementarStock(int productoId, int cantidad);
    Producto actualizar(Producto producto);

    // === AGREGAR ESTE MÉTODO ===
    List<Producto> listarPorProveedor(int proveedorId);
}