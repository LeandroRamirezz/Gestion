package proyecto.sistema.inventario.Inventario.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import proyecto.sistema.inventario.Inventario.Model.Rol;
import proyecto.sistema.inventario.Inventario.Model.Usuario;
import proyecto.sistema.inventario.Inventario.Repository.UsuarioRepository;
import proyecto.sistema.inventario.Inventario.service.UsuarioServices;

import java.util.Arrays;

@Controller
@RequestMapping("/admin/usuarios")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioAdminController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioServices usuarioServices;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    private String getEmailUsuarioActual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    // Listar todos los usuarios (excepto el admin actual)
    @GetMapping
    public String listarUsuarios(@RequestParam(defaultValue = "0") int page,
                                 Model model,
                                 HttpServletRequest request) {
        String emailActual = getEmailUsuarioActual();

        Pageable pageable = PageRequest.of(page, 10);

        // Obtener usuarios excluyendo al usuario actual
        Page<Usuario> usuarios = usuarioRepository.findAllExcludingEmail(emailActual, pageable);

        model.addAttribute("usuarios", usuarios);
        model.addAttribute("emailActual", emailActual);
        model.addAttribute("currentPage", usuarios.getNumber());
        model.addAttribute("totalPages", usuarios.getTotalPages());
        model.addAttribute("url", request.getRequestURI());

        return "admin/listar-usuario";
    }

    // Mostrar formulario para crear usuario
    @GetMapping("/crear")
    public String mostrarFormularioCrearUsuario(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", Arrays.asList("ROLE_USER", "ROLE_ADMIN"));
        return "admin/crear-usuario";
    }

    // Crear usuario con rol específico
    @PostMapping("/crear")
    public String crearUsuario(@RequestParam String nombre,
                               @RequestParam String apellido,
                               @RequestParam String email,
                               @RequestParam String password,
                               @RequestParam String rol,
                               RedirectAttributes redirectAttributes) {
        try {
            // Verificar si el email ya existe
            Usuario usuarioExistente = usuarioRepository.findByEmail(email);
            if (usuarioExistente != null) {
                redirectAttributes.addFlashAttribute("error", "El email ya está registrado");
                return "redirect:/admin/usuarios/crear";
            }

            Usuario nuevoUsuario = new Usuario();
            nuevoUsuario.setNombre(nombre);
            nuevoUsuario.setApellido(apellido);
            nuevoUsuario.setEmail(email);
            nuevoUsuario.setPassword(password);

            usuarioServices.saveWithRole(nuevoUsuario, rol);

            redirectAttributes.addFlashAttribute("success", "Usuario creado exitosamente");
            return "redirect:/admin/usuarios";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear usuario: " + e.getMessage());
            return "redirect:/admin/usuarios/crear";
        }
    }

    // Mostrar formulario para editar usuario
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditarUsuario(@PathVariable int id,
                                                 Model model,
                                                 RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = usuarioRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // Verificar si está intentando editar su propio usuario
            String emailActual = getEmailUsuarioActual();
            if (usuario.getEmail().equals(emailActual)) {
                redirectAttributes.addFlashAttribute("error",
                        "No puedes editar tu propio usuario desde aquí. Usa 'Mi Perfil'");
                return "redirect:/admin/usuarios";
            }

            model.addAttribute("usuario", usuario);
            model.addAttribute("roles", Arrays.asList("ROLE_USER", "ROLE_ADMIN"));

            // Obtener el rol actual del usuario
            String rolActual = usuario.getRoles().isEmpty() ? "ROLE_USER" :
                    usuario.getRoles().iterator().next().getNombre();
            model.addAttribute("rolActual", rolActual);

            return "admin/editar-usuario";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
            return "redirect:/admin/usuarios";
        }
    }

    // Actualizar usuario
    @PostMapping("/editar/{id}")
    public String actualizarUsuario(@PathVariable int id,
                                    @RequestParam String nombre,
                                    @RequestParam String apellido,
                                    @RequestParam String email,
                                    @RequestParam(required = false) String password,
                                    @RequestParam String rol,
                                    RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = usuarioRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // Verificar que no está editando su propio usuario
            String emailActual = getEmailUsuarioActual();
            if (usuario.getEmail().equals(emailActual)) {
                redirectAttributes.addFlashAttribute("error",
                        "No puedes editar tu propio usuario desde aquí");
                return "redirect:/admin/usuarios";
            }

            usuario.setNombre(nombre);
            usuario.setApellido(apellido);
            usuario.setEmail(email);

            // Solo actualizar contraseña si se proporcionó una nueva
            if (password != null && !password.isEmpty()) {
                usuario.setPassword(passwordEncoder.encode(password));
            }

            // Actualizar rol
            usuario.getRoles().clear();
            usuario.getRoles().add(new Rol(rol));

            usuarioRepository.save(usuario);

            redirectAttributes.addFlashAttribute("success", "Usuario actualizado exitosamente");
            return "redirect:/admin/usuarios";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar usuario: " + e.getMessage());
            return "redirect:/admin/usuarios/editar/" + id;
        }
    }

    // Eliminar usuario
    @GetMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = usuarioRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // Verificar que no está intentando eliminarse a sí mismo
            String emailActual = getEmailUsuarioActual();
            if (usuario.getEmail().equals(emailActual)) {
                redirectAttributes.addFlashAttribute("error",
                        "¡No puedes eliminar tu propio usuario!");
                return "redirect:/admin/usuarios";
            }

            usuarioRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Usuario eliminado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar usuario: " + e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    // Buscar usuarios
    @GetMapping("/buscar")
    public String buscarUsuarios(@RequestParam(required = false) String busqueda,
                                 @RequestParam(defaultValue = "0") int page,
                                 Model model,
                                 HttpServletRequest request) {
        // Obtener email del usuario actual
        String emailActual = getEmailUsuarioActual();

        Pageable pageable = PageRequest.of(page, 10);
        Page<Usuario> usuarios;

        // Si hay término de búsqueda, buscar; sino, listar todos
        if (busqueda != null && !busqueda.trim().isEmpty()) {
            usuarios = usuarioRepository.searchExcludingEmail(emailActual, busqueda.trim(), pageable);
        } else {
            usuarios = usuarioRepository.findAllExcludingEmail(emailActual, pageable);
        }

        model.addAttribute("usuarios", usuarios);
        model.addAttribute("emailActual", emailActual);
        model.addAttribute("currentPage", usuarios.getNumber());
        model.addAttribute("totalPages", usuarios.getTotalPages());

        // Construir URL para paginación
        String url = "/admin/usuarios/buscar";
        if (busqueda != null && !busqueda.trim().isEmpty()) {
            url += "?busqueda=" + busqueda.trim();
        }
        model.addAttribute("url", url);

        return "admin/listar-usuario";
    }
}