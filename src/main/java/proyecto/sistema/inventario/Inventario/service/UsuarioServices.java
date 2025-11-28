package proyecto.sistema.inventario.Inventario.service;

import org.springframework.security.core.userdetails.UserDetailsService;
import proyecto.sistema.inventario.Inventario.Model.Usuario;

public interface UsuarioServices extends UserDetailsService {
    Usuario save(Usuario usuario);
    Usuario saveWithRole(Usuario usuario, String roleName);
    Usuario createAdmin(String nombre, String apellido, String email, String password);
    Usuario obtenerPorEmail(String email);
}