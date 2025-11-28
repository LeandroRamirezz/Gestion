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
import proyecto.sistema.inventario.Inventario.Model.Compra;
import proyecto.sistema.inventario.Inventario.dto.CompraRequest;
import proyecto.sistema.inventario.Inventario.service.CompraServices;
import proyecto.sistema.inventario.Inventario.service.ProductoServices;
import proyecto.sistema.inventario.Inventario.service.ProveedorServices;

@Controller
@RequestMapping("/compras")
@PreAuthorize("hasRole('ADMIN')")
public class CompraController {

    @Autowired
    private CompraServices compraServices;

    @Autowired
    private ProductoServices productoServices;

    @Autowired
    private ProveedorServices proveedorServices;

    // Listar compras
    @GetMapping
    public String listarCompras(@RequestParam(defaultValue = "0") int page,
                                Model model,
                                HttpServletRequest request) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by("fecha").descending());
        Page<Compra> compras = compraServices.listarCompras(pageable);

        model.addAttribute("compras", compras);
        model.addAttribute("currentPage", compras.getNumber());
        model.addAttribute("totalPages", compras.getTotalPages());
        model.addAttribute("url", request.getRequestURI());

        return "listado-compras";
    }

    // Mostrar formulario para crear compra
    @GetMapping("/crear")
    public String mostrarFormularioCrearCompra(Model model) {
        // CORRECCIÓN: Se usa listarTodos() para coincidir con la interfaz CrudService de ProductoServices
        model.addAttribute("productos", productoServices.listarTodos());

        // Se mantiene listarTodosProveedores() porque tu interfaz ProveedorServices así lo define actualmente
        model.addAttribute("proveedores", proveedorServices.listarTodosProveedores());

        model.addAttribute("compraRequest", new CompraRequest());
        return "crear-compra";
    }

    // Crear compra
    @PostMapping("/crear")
    public String crearCompra(@ModelAttribute CompraRequest compraRequest,
                              RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String emailUsuario = auth.getName();

            compraServices.crearCompra(compraRequest, emailUsuario);

            redirectAttributes.addFlashAttribute("success", "Compra registrada exitosamente");
            return "redirect:/compras";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear compra: " + e.getMessage());
            return "redirect:/compras/crear";
        }
    }

    // Ver detalle de compra
    @GetMapping("/{id}")
    public String verDetalleCompra(@PathVariable int id, Model model) {
        try {
            Compra compra = compraServices.obtenerCompraPorId(id);
            model.addAttribute("compra", compra);
            return "detalle-compra";
        } catch (Exception e) {
            return "redirect:/compras";
        }
    }

    // Recibir compra (actualiza stock)
    @PostMapping("/{id}/recibir")
    public String recibirCompra(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            compraServices.recibirCompra(id);
            redirectAttributes.addFlashAttribute("success", "Compra recibida exitosamente. Stock actualizado.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al recibir compra: " + e.getMessage());
        }
        return "redirect:/compras";
    }

    // Cancelar compra
    @PostMapping("/{id}/cancelar")
    public String cancelarCompra(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            compraServices.cancelarCompra(id);
            redirectAttributes.addFlashAttribute("success", "Compra cancelada exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cancelar compra: " + e.getMessage());
        }
        return "redirect:/compras";
    }

    // Filtrar por estado
    @GetMapping("/estado/{estado}")
    public String filtrarPorEstado(@PathVariable String estado,
                                   @RequestParam(defaultValue = "0") int page,
                                   Model model) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by("fecha").descending());
        Page<Compra> compras = compraServices.buscarComprasPorEstado(estado, pageable);

        model.addAttribute("compras", compras);
        model.addAttribute("currentPage", compras.getNumber());
        model.addAttribute("totalPages", compras.getTotalPages());
        model.addAttribute("url", "/compras/estado/" + estado);
        model.addAttribute("estado", estado);

        return "listado-compras";
    }
}