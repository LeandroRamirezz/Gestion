package proyecto.sistema.inventario.Inventario.service.base;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BusquedaService<T> {
    Page<T> buscarPorNombre(String nombre, Pageable pageable);
}