package proyecto.sistema.inventario.Inventario.controller;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import proyecto.sistema.inventario.Inventario.Model.Categoria;
import proyecto.sistema.inventario.Inventario.Model.Producto;
import proyecto.sistema.inventario.Inventario.Model.Proveedor;
import proyecto.sistema.inventario.Inventario.service.CategoriaServices;
import proyecto.sistema.inventario.Inventario.service.ProductoServices;
import proyecto.sistema.inventario.Inventario.service.ProveedorServices;

import java.util.List;

@Controller
public class ProductoController {
    @Autowired
    private ProductoServices productoServices;
    @Autowired
    private CategoriaServices categoriaServices;
    @Autowired
    private ProveedorServices proveedorServices;

    // Listar productos
    @GetMapping("/productos")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public String vistaListaProductos(@RequestParam(defaultValue = "0") int page, Model model, HttpServletRequest request) {
        Pageable pageable = PageRequest.of(page, 6);
        Page<Producto> productos = productoServices.listarProductos(pageable);
        model.addAttribute("productos", productos);
        model.addAttribute("currentPage", productos.getNumber());
        model.addAttribute("totalPages", productos.getTotalPages());
        model.addAttribute("url", request.getRequestURI());
        return "listado-productos";
    }

    // Mostrar formulario crear producto
    @GetMapping("/productos/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormularioCrearProducto(Model model) {
        List<Categoria> categorias = categoriaServices.listarTodasCategorias();
        model.addAttribute("categorias", categorias);
        List<Proveedor> proveedores = proveedorServices.listarTodosProveedores();
        model.addAttribute("proveedores", proveedores);
        model.addAttribute("inventario", new Producto());
        return "crear-producto";
    }

    // Crear producto
    @PostMapping("/productos")
    @PreAuthorize("hasRole('ADMIN')")
    public String crearProducto(@RequestParam String nombre,
                                @RequestParam String descripcion,
                                @RequestParam Float stock,
                                @RequestParam Float precioCompra,
                                @RequestParam Float precioVenta,
                                @RequestParam Float porcentajeGanancia,
                                @RequestParam Integer categoriaId,
                                @RequestParam Integer proveedorId,
                                RedirectAttributes redirectAttributes) {
        try {
            Categoria categoria = categoriaServices.obtenerCategoriaPorId(categoriaId);
            Proveedor proveedor = proveedorServices.obtenerProveedorPorId(proveedorId);

            Producto producto = new Producto();
            producto.setNombre(nombre);
            producto.setStock(stock);
            producto.setDescripcion(descripcion);
            producto.setPrecioCompra(precioCompra);
            producto.setPrecioVenta(precioVenta);
            producto.setPorcentajeGanancia(porcentajeGanancia);
            producto.setCategoria(categoria);
            producto.setProveedor(proveedor);

            // Validar antes de guardar
            if (!producto.validarPrecioVenta()) {
                redirectAttributes.addFlashAttribute("error",
                        "❌ El precio de venta ($" + precioVenta + ") no puede ser menor al precio de compra ($" + precioCompra + ")");
                return "redirect:/productos/crear";
            }

            productoServices.guardarProducto(producto);

            redirectAttributes.addFlashAttribute("success",
                    "✅ Producto creado exitosamente con " + String.format("%.2f", porcentajeGanancia) + "% de ganancia");

            return "redirect:/productos";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear producto: " + e.getMessage());
            return "redirect:/productos/crear";
        }
    }

    // Mostrar formulario editar producto
    @GetMapping("/productos/editar/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormEditarProducto(@PathVariable int id, Model model) {
        Producto producto = productoServices.obtenerProductoPorId(id);

        // Calcular porcentaje de ganancia actual
        producto.calcularPorcentajeGanancia();

        model.addAttribute("producto", producto);
        model.addAttribute("categorias", categoriaServices.listarTodasCategorias());
        model.addAttribute("proveedores", proveedorServices.listarTodosProveedores());
        return "editar-producto";
    }

    // Actualizar producto
    @PostMapping("/productos/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String actualizarProducto(@PathVariable int id,
                                     @ModelAttribute("inventario") Producto producto,
                                     @RequestParam Float porcentajeGanancia,
                                     RedirectAttributes redirectAttributes) {
        try {
            Producto producto1 = productoServices.obtenerProductoPorId(id);

            // Actualizar campos básicos
            producto1.setId(id);
            producto1.setNombre(producto.getNombre());
            producto1.setDescripcion(producto.getDescripcion());
            producto1.setStock(producto.getStock());
            producto1.setPrecioCompra(producto.getPrecioCompra());
            producto1.setPrecioVenta(producto.getPrecioVenta());
            producto1.setPorcentajeGanancia(porcentajeGanancia);
            producto1.setCategoria(producto.getCategoria());
            producto1.setProveedor(producto.getProveedor());

            // Validar antes de actualizar
            if (!producto1.validarPrecioVenta()) {
                redirectAttributes.addFlashAttribute("error",
                        "❌ El precio de venta ($" + producto.getPrecioVenta() +
                                ") no puede ser menor al precio de compra ($" + producto.getPrecioCompra() + ")");
                return "redirect:/productos/editar/" + id;
            }

            productoServices.actualizarProducto(producto1);

            redirectAttributes.addFlashAttribute("success",
                    "✅ Producto actualizado exitosamente. Margen de ganancia: " +
                            String.format("%.2f", producto1.getPorcentajeGanancia()) + "%");

            return "redirect:/productos";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar producto: " + e.getMessage());
            return "redirect:/productos/editar/" + id;
        }
    }

    // Eliminar producto
    @GetMapping("/productos/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String eliminarProducto(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            productoServices.eliminarProductoPorId(id);
            redirectAttributes.addFlashAttribute("success", "✅ Producto eliminado correctamente.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }

    // Buscar productos
    @GetMapping("/productos/buscar")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public String buscarProductoPorNombre(
            @RequestParam String nombre,
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {
        int pageSize = 6;
        Pageable pageable = PageRequest.of(page, pageSize);
        Page<Producto> productos = productoServices.buscarProductoPorNombre(nombre, pageable);

        model.addAttribute("productos", productos);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productos.getTotalPages());
        model.addAttribute("url", "/productos/buscar?nombre=" + nombre);

        return "listado-productos";
    }
}