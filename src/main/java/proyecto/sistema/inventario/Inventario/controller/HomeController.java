package proyecto.sistema.inventario.Inventario.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import proyecto.sistema.inventario.Inventario.service.CategoriaServices;
import proyecto.sistema.inventario.Inventario.service.CompraServices;
import proyecto.sistema.inventario.Inventario.service.ProductoServices;
import proyecto.sistema.inventario.Inventario.service.ProveedorServices;
import proyecto.sistema.inventario.Inventario.service.VentaServices;

@Controller
@RequestMapping("/")
public class HomeController {

    @Autowired
    CategoriaServices categoriaServices;

    @Autowired
    ProductoServices productoServices;

    @Autowired
    ProveedorServices proveedorServices;

    @Autowired
    VentaServices ventaServices;

    @Autowired
    CompraServices compraServices;

    @GetMapping("/home")
    public String viewHome(Model model) {
        model.addAttribute("countProductos", productoServices.countProductos());
        model.addAttribute("countCategorias", categoriaServices.countCategorias());
        model.addAttribute("countProveedores", proveedorServices.countProveedor());
        model.addAttribute("countVentas", ventaServices.contarVentas());
        model.addAttribute("totalVentas", ventaServices.obtenerTotalVentas());

        // Nuevos atributos para compras
        model.addAttribute("countCompras", compraServices.contarCompras());
        model.addAttribute("totalCompras", compraServices.obtenerTotalCompras());

        return "home";
    }
}