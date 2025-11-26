package proyecto.sistema.inventario.Inventario.controller.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import proyecto.sistema.inventario.Inventario.Model.Producto;
import proyecto.sistema.inventario.Inventario.service.CategoriaServices;
import proyecto.sistema.inventario.Inventario.service.ProductoServices;
import proyecto.sistema.inventario.Inventario.service.ProveedorServices;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ProductoRestController {

    @Autowired
    private ProductoServices productoServices;

    @Autowired
    private CategoriaServices categoriaServices;

    @Autowired
    private ProveedorServices proveedorServices;

    // Listar productos - USER y ADMIN
    @GetMapping("/productos")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Page<Producto>> listarProductos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Producto> productos = productoServices.listarProductos(pageable);
        return ResponseEntity.ok(productos);
    }

    // Obtener producto por ID - USER y ADMIN
    @GetMapping("/productos/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> obtenerProducto(@PathVariable int id) {
        try {
            Producto producto = productoServices.obtenerProductoPorId(id);
            return ResponseEntity.ok(producto);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Crear producto - USER y ADMIN
    @PostMapping("/productos")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> crearProducto(@RequestBody Producto producto) {
        try {
            Producto nuevoProducto = productoServices.guardarProducto(producto);
            return ResponseEntity.ok(nuevoProducto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al crear producto: " + e.getMessage());
        }
    }

    // Actualizar producto
    @PutMapping("/productos/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> actualizarProducto(@PathVariable int id, @RequestBody Producto producto) {
        try {
            Producto productoExistente = productoServices.obtenerProductoPorId(id);
            producto.setId(id);
            Producto productoActualizado = productoServices.actualizarProducto(producto);
            return ResponseEntity.ok(productoActualizado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar producto: " + e.getMessage());
        }
    }

    @DeleteMapping("/productos/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> eliminarProducto(@PathVariable int id) {
        try {
            productoServices.eliminarProductoPorId(id);
            return ResponseEntity.ok().body("Producto eliminado exitosamente.");
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(e.getMessage());
        }
    }

    // Buscar productos - USER y ADMIN
    @GetMapping("/productos/buscar")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Page<Producto>> buscarProductos(
            @RequestParam String nombre,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Producto> productos = productoServices.buscarProductoPorNombre(nombre, pageable);
        return ResponseEntity.ok(productos);
    }
}
