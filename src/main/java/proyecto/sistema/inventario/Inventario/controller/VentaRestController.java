package proyecto.sistema.inventario.Inventario.controller.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import proyecto.sistema.inventario.Inventario.Model.Venta;
import proyecto.sistema.inventario.Inventario.dto.VentaRequest;
import proyecto.sistema.inventario.Inventario.service.VentaServices;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class VentaRestController {

    @Autowired
    private VentaServices ventaServices;

    // Listar ventas
    @GetMapping("/ventas")
    public ResponseEntity<Page<Venta>> listarVentas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fecha").descending());
        Page<Venta> ventas = ventaServices.listarVentas(pageable);
        return ResponseEntity.ok(ventas);
    }

    // Obtener venta por ID
    @GetMapping("/ventas/{id}")
    public ResponseEntity<?> obtenerVenta(@PathVariable int id) {
        try {
            Venta venta = ventaServices.obtenerVentaPorId(id);
            return ResponseEntity.ok(venta);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Crear venta
    @PostMapping("/ventas")
    public ResponseEntity<?> crearVenta(@RequestBody VentaRequest ventaRequest,
                                        Authentication authentication) {
        try {
            String emailUsuario = authentication.getName();
            Venta nuevaVenta = ventaServices.crearVenta(ventaRequest, emailUsuario);
            return ResponseEntity.ok(nuevaVenta);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al crear venta: " + e.getMessage());
        }
    }

    // Cancelar venta
    @PostMapping("/ventas/{id}/cancelar")
    public ResponseEntity<?> cancelarVenta(@PathVariable int id) {
        try {
            Venta venta = ventaServices.cancelarVenta(id);
            return ResponseEntity.ok(venta);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al cancelar venta: " + e.getMessage());
        }
    }

    // Buscar ventas por cliente
    @GetMapping("/ventas/buscar")
    public ResponseEntity<Page<Venta>> buscarVentas(
            @RequestParam String cliente,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fecha").descending());
        Page<Venta> ventas = ventaServices.buscarVentasPorCliente(cliente, pageable);
        return ResponseEntity.ok(ventas);
    }

    // Estadísticas
    @GetMapping("/ventas/estadisticas")
    public ResponseEntity<?> obtenerEstadisticas() {
        return ResponseEntity.ok(new java.util.HashMap<String, Object>() {{
            put("totalVentas", ventaServices.contarVentas());
            put("montoTotal", ventaServices.obtenerTotalVentas());
            put("ventasRecientes", ventaServices.obtenerVentasRecientes());
        }});
    }
}