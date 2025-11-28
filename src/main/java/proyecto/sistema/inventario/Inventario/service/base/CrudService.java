package proyecto.sistema.inventario.Inventario.service.base;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface CrudService<T, ID> {
    T guardar(T entidad);
    T obtenerPorId(ID id);
    List<T> listarTodos();
    void eliminar(ID id);
    Page<T> listarPaginado(Pageable pageable);
    long contar();
}