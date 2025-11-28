package proyecto.sistema.inventario.Inventario.controller; // Asegúrate que el package sea el correcto (a veces es .controller.rest)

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

import java.util.List;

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

        // CORRECCIÓN: listarProductos -> listarPaginado
        Page<Producto> productos = productoServices.listarPaginado(pageable);
        return ResponseEntity.ok(productos);
    }

    // Obtener producto por ID - USER y ADMIN
    @GetMapping("/productos/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> obtenerProducto(@PathVariable int id) {
        try {
            // CORRECCIÓN: obtenerProductoPorId -> obtenerPorId
            Producto producto = productoServices.obtenerPorId(id);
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
            // CORRECCIÓN: guardarProducto -> guardar
            Producto nuevoProducto = productoServices.guardar(producto);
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
            // Verificamos que existe (opcional, ya que actualizar lo hará, pero buena práctica en REST)
            productoServices.obtenerPorId(id);

            producto.setId(id);
            // CORRECCIÓN: actualizarProducto -> actualizar
            Producto productoActualizado = productoServices.actualizar(producto);
            return ResponseEntity.ok(productoActualizado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar producto: " + e.getMessage());
        }
    }

    @DeleteMapping("/productos/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> eliminarProducto(@PathVariable int id) {
        try {
            // CORRECCIÓN: eliminarProductoPorId -> eliminar
            productoServices.eliminar(id);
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

        // CORRECCIÓN: buscarProductoPorNombre -> buscarPorNombre
        Page<Producto> productos = productoServices.buscarPorNombre(nombre, pageable);
        return ResponseEntity.ok(productos);
    }
    // En ProductoRestController.java

    // AGREGA ESTE NUEVO MÉTODO
    @GetMapping("/productos/proveedor/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<Producto>> listarPorProveedor(@PathVariable int id) {
        try {
            // Nota: Debes agregar este método 'listarPorProveedor' en tu ProductoServices e implementación
            // O usar directamente el repositorio si es una consulta simple (aunque lo ideal es pasar por servicio)
            // Aquí asumo que lo agregas al servicio, o usas repo directo temporalmente:
            // List<Producto> productos = productoRepository.findByProveedorId(id);

            // Lo correcto es agregarlo a tu ProductoServicesImp:
            List<Producto> productos = productoServices.listarPorProveedor(id);
            return ResponseEntity.ok(productos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}