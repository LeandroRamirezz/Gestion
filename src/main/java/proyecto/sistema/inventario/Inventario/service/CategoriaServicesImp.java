package proyecto.sistema.inventario.Inventario.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import proyecto.sistema.inventario.Inventario.Model.Categoria;
import proyecto.sistema.inventario.Inventario.Repository.CategoriaRepository;
import proyecto.sistema.inventario.Inventario.exception.EntityNotFoundException;
import proyecto.sistema.inventario.Inventario.service.CategoriaServices;

import java.util.List;

@Service
@Transactional
public class CategoriaServicesImp implements CategoriaServices {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Override
    public Page<Categoria> listarCategorias(Pageable pageable) {
        return categoriaRepository.findAll(pageable);
    }

    @Override
    public List<Categoria> listarTodasCategorias() {
        return categoriaRepository.findAll();
    }

    @Override
    public Categoria obtenerCategoriaPorId(int id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Categoría", id));
    }

    @Override
    public Categoria guardarCategoria(Categoria categoria) {
        validarCategoria(categoria);
        return categoriaRepository.save(categoria);
    }

    @Override
    public Categoria actualizarCategoria(Categoria categoria) {
        Categoria existente = obtenerCategoriaPorId(categoria.getId());
        existente.setNombre(categoria.getNombre());
        validarCategoria(existente);
        return categoriaRepository.save(existente);
    }

    @Override
    public void eliminarCategoriaPorId(int id) {
        Categoria categoria = obtenerCategoriaPorId(id);

        if (categoria.getProductoList() != null && !categoria.getProductoList().isEmpty()) {
            throw new IllegalStateException(
                    "No se puede eliminar la categoría porque tiene productos asociados"
            );
        }

        categoriaRepository.deleteById(id);
    }

    @Override
    public long countCategorias() {
        return categoriaRepository.count();
    }

    @Override
    public Page<Categoria> buscarCategoriasPorNombre(String nombre, Pageable pageable) {
        return categoriaRepository.findByNombreContainingIgnoreCase(nombre, pageable);
    }

    private void validarCategoria(Categoria categoria) {
        if (categoria.getNombre() == null || categoria.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío");
        }
        if (categoria.getNombre().length() > 20) {
            throw new IllegalArgumentException("El nombre de la categoría no puede exceder 20 caracteres");
        }
    }
}
