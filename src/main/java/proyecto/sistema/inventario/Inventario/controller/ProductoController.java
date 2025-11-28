package proyecto.sistema.inventario.Inventario.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import proyecto.sistema.inventario.Inventario.Model.Producto;
import proyecto.sistema.inventario.Inventario.controller.base.BaseController;
import proyecto.sistema.inventario.Inventario.service.CategoriaServices;
import proyecto.sistema.inventario.Inventario.service.ProductoServices;
import proyecto.sistema.inventario.Inventario.service.ProveedorServices;
import proyecto.sistema.inventario.Inventario.service.base.CrudService;

@Controller
@RequestMapping("/productos")
public class ProductoController extends BaseController<Producto, Integer> {

    @Autowired
    private ProductoServices productoService;

    @Autowired
    private CategoriaServices categoriaService;

    @Autowired
    private ProveedorServices proveedorService;

    @Override
    protected CrudService<Producto, Integer> getService() {
        return productoService;
    }

    @Override
    protected String getEntityListName() {
        return "productos";
    }

    @Override
    protected String getListViewName() {
        return "listado-productos";
    }

    @Override
    protected int getPageSize() {
        return 6;
    }

    @GetMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormularioCrear(Model model) {
        prepararFormulario(model, new Producto());
        return "crear-producto";
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String crear(@RequestParam String nombre,
                        @RequestParam String descripcion,
                        @RequestParam Integer stock,
                        @RequestParam Float precioCompra,
                        @RequestParam Float precioVenta,
                        @RequestParam Float porcentajeGanancia,
                        @RequestParam Integer categoriaId,
                        @RequestParam Integer proveedorId,
                        RedirectAttributes redirectAttributes) {
        try {
            Producto producto = new Producto();
            producto.setNombre(nombre);
            producto.setDescripcion(descripcion);
            producto.setStock(stock);
            producto.setPrecioCompra(precioCompra);
            producto.setPrecioVenta(precioVenta);
            producto.setPorcentajeGanancia(porcentajeGanancia);
            producto.setCategoria(categoriaService.obtenerCategoriaPorId(categoriaId));
            producto.setProveedor(proveedorService.obtenerProveedorPorId(proveedorId));

            productoService.guardar(producto);

            redirectAttributes.addFlashAttribute("success",
                    "✅ Producto creado exitosamente");
            return "redirect:/productos";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "❌ Error: " + e.getMessage());
            return "redirect:/productos/crear";
        }
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormularioEditar(@PathVariable int id, Model model) {
        Producto producto = productoService.obtenerPorId(id);
        producto.calcularPorcentajeGanancia();
        prepararFormulario(model, producto);
        return "editar-producto";
    }

    @PostMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String actualizar(@PathVariable int id,
                             @ModelAttribute Producto producto,
                             @RequestParam Float porcentajeGanancia,
                             RedirectAttributes redirectAttributes) {
        try {
            producto.setId(id);
            producto.setPorcentajeGanancia(porcentajeGanancia);
            productoService.actualizar(producto);

            redirectAttributes.addFlashAttribute("success",
                    "✅ Producto actualizado exitosamente");
            return "redirect:/productos";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "❌ Error: " + e.getMessage());
            return "redirect:/productos/editar/" + id;
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String eliminar(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            productoService.eliminar(id);
            redirectAttributes.addFlashAttribute("success",
                    "✅ Producto eliminado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "❌ " + e.getMessage());
        }
        return "redirect:/productos";
    }

    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public String buscar(@RequestParam String nombre,
                         @RequestParam(defaultValue = "0") int page,
                         Model model,
                         HttpServletRequest request) {
        Pageable pageable = PageRequest.of(page, getPageSize());
        Page<Producto> productos = productoService.buscarPorNombre(nombre, pageable);

        model.addAttribute("productos", productos);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productos.getTotalPages());
        model.addAttribute("url", "/productos/buscar?nombre=" + nombre);

        return "listado-productos";
    }

    private void prepararFormulario(Model model, Producto producto) {
        model.addAttribute("producto", producto);
        model.addAttribute("categorias", categoriaService.listarTodasCategorias());
        model.addAttribute("proveedores", proveedorService.listarTodosProveedores());
    }
}