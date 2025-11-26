package proyecto.sistema.inventario.Inventario.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import proyecto.sistema.inventario.Inventario.Model.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Usuario findByEmail(String email);

    // Método para buscar usuarios excluyendo uno específico por email
    @Query("SELECT u FROM Usuario u WHERE u.email != :email")
    Page<Usuario> findAllExcludingEmail(@Param("email") String email, Pageable pageable);

    // Método para buscar por nombre excluyendo un email
    @Query("SELECT u FROM Usuario u WHERE u.email != :email AND " +
            "(LOWER(u.nombre) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(u.apellido) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Usuario> searchExcludingEmail(@Param("email") String email,
                                       @Param("searchTerm") String searchTerm,
                                       Pageable pageable);
}