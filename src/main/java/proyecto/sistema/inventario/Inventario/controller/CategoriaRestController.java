package proyecto.sistema.inventario.Inventario.controller.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import proyecto.sistema.inventario.Inventario.Model.Categoria;
import proyecto.sistema.inventario.Inventario.service.CategoriaServices;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CategoriaRestController {

    @Autowired
    private CategoriaServices categoriaServices;

    // Listar categorías - Todos autenticados
    @GetMapping("/categorias")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<Categoria>> listarCategorias(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Categoria> categorias = categoriaServices.listarCategorias(pageable);
        return ResponseEntity.ok(categorias);
    }

    // Crear categoría - Solo ADMIN
    @PostMapping("/admin/categorias")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> crearCategoria(@RequestBody Categoria categoria) {
        try {
            Categoria nuevaCategoria = categoriaServices.guardarCategoria(categoria);
            return ResponseEntity.ok(nuevaCategoria);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al crear categoría: " + e.getMessage());
        }
    }

    // Actualizar categoría - Solo ADMIN
    @PutMapping("/admin/categorias/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> actualizarCategoria(@PathVariable int id, @RequestBody Categoria categoria) {
        try {
            categoria.setId(id);
            Categoria categoriaActualizada = categoriaServices.actualizarCategoria(categoria);
            return ResponseEntity.ok(categoriaActualizada);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar categoría: " + e.getMessage());
        }
    }

    // Eliminar categoría - Solo ADMIN
    @DeleteMapping("/admin/categorias/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> eliminarCategoria(@PathVariable int id) {
        try {
            categoriaServices.eliminarCategoriaPorId(id);
            return ResponseEntity.ok().body("Categoría eliminada exitosamente");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al eliminar categoría: " + e.getMessage());
        }
    }
}