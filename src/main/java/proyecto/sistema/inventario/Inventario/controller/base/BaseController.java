package proyecto.sistema.inventario.Inventario.controller.base;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import proyecto.sistema.inventario.Inventario.service.base.CrudService;

import jakarta.servlet.http.HttpServletRequest;

public abstract class BaseController<T, ID> {

    protected abstract CrudService<T, ID> getService();

    @GetMapping
    public String listar(@RequestParam(defaultValue = "0") int page,
                         Model model,
                         HttpServletRequest request) {
        Pageable pageable = PageRequest.of(page, getPageSize());
        Page<T> entidades = getService().listarPaginado(pageable);

        model.addAttribute(getEntityListName(), entidades);
        model.addAttribute("currentPage", entidades.getNumber());
        model.addAttribute("totalPages", entidades.getTotalPages());
        model.addAttribute("url", request.getRequestURI());

        return getListViewName();
    }

    protected int getPageSize() {
        return 10;
    }

    protected abstract String getEntityListName();
    protected abstract String getListViewName();
}