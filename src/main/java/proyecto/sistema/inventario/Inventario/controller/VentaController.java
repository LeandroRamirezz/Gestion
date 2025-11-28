package proyecto.sistema.inventario.Inventario.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import proyecto.sistema.inventario.Inventario.Model.Venta;
import proyecto.sistema.inventario.Inventario.dto.VentaRequest;
import proyecto.sistema.inventario.Inventario.service.ProductoServices;
import proyecto.sistema.inventario.Inventario.service.VentaServices;

@Controller
@RequestMapping("/ventas")
@PreAuthorize("hasRole('ADMIN')")
public class VentaController {

    @Autowired
    private VentaServices ventaServices;

    @Autowired
    private ProductoServices productoServices;

    // Listar ventas (historial)
    @GetMapping
    public String listarVentas(@RequestParam(defaultValue = "0") int page,
                               Model model,
                               HttpServletRequest request) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by("fecha").descending());
        Page<Venta> ventas = ventaServices.listarVentas(pageable);

        model.addAttribute("ventas", ventas);
        model.addAttribute("currentPage", ventas.getNumber());
        model.addAttribute("totalPages", ventas.getTotalPages());
        model.addAttribute("url", request.getRequestURI());

        return "listado-ventas";
    }

    // Mostrar formulario para crear venta
    @GetMapping("/crear")
    public String mostrarFormularioCrearVenta(Model model) {
        // CORRECCIÓN: Se cambió listarTodosProductos() por listarTodos()
        model.addAttribute("productos", productoServices.listarTodos());

        model.addAttribute("ventaRequest", new VentaRequest());
        return "crear-venta";
    }

    // Crear venta
    @PostMapping("/crear")
    public String crearVenta(@ModelAttribute VentaRequest ventaRequest,
                             RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String emailUsuario = auth.getName();

            ventaServices.crearVenta(ventaRequest, emailUsuario);

            redirectAttributes.addFlashAttribute("success", "Venta creada exitosamente");
            return "redirect:/ventas";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear venta: " + e.getMessage());
            return "redirect:/ventas/crear";
        }
    }

    // Ver detalle de venta
    @GetMapping("/{id}")
    public String verDetalleVenta(@PathVariable int id, Model model) {
        try {
            Venta venta = ventaServices.obtenerVentaPorId(id);
            model.addAttribute("venta", venta);
            return "detalle-venta";
        } catch (Exception e) {
            return "redirect:/ventas";
        }
    }

    // Cancelar venta
    @PostMapping("/{id}/cancelar")
    public String cancelarVenta(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            ventaServices.cancelarVenta(id);
            redirectAttributes.addFlashAttribute("success", "Venta cancelada exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cancelar venta: " + e.getMessage());
        }
        return "redirect:/ventas";
    }

    // Buscar ventas por cliente
    @GetMapping("/buscar")
    public String buscarVentas(@RequestParam String cliente,
                               @RequestParam(defaultValue = "0") int page,
                               Model model,
                               HttpServletRequest request) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by("fecha").descending());
        Page<Venta> ventas = ventaServices.buscarVentasPorCliente(cliente, pageable);

        model.addAttribute("ventas", ventas);
        model.addAttribute("currentPage", ventas.getNumber());
        model.addAttribute("totalPages", ventas.getTotalPages());
        model.addAttribute("url", request.getRequestURI() + "?cliente=" + cliente);
        model.addAttribute("cliente", cliente);

        return "listado-ventas";
    }
}