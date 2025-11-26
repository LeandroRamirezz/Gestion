package proyecto.sistema.inventario.Inventario.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import proyecto.sistema.inventario.Inventario.Model.Usuario;
import proyecto.sistema.inventario.Inventario.Repository.UsuarioRepository;
import proyecto.sistema.inventario.Inventario.service.UsuarioServices;

/**
 * Inicializador que crea un usuario administrador por defecto si no existe
 */
@Component
public class AdminInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioServices usuarioServices;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public void run(String... args) throws Exception {
        // Verificar si ya existe un admin
        Usuario existingAdmin = usuarioRepository.findByEmail("admin@inventario.com");

        if (existingAdmin == null) {
            // Crear usuario admin por defecto
            usuarioServices.createAdmin(
                    "Admin",
                    "Sistema",
                    "admin@inventario.com",
                    "admin123"
            );
        } else {
            System.out.println(" Usuario administrador ya existe");
        }
    }
}