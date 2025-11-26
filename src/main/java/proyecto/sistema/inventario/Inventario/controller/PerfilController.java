    package proyecto.sistema.inventario.Inventario.controller;
    
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.security.core.Authentication;
    import org.springframework.security.core.context.SecurityContextHolder;
    import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
    import org.springframework.stereotype.Controller;
    import org.springframework.ui.Model;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.PostMapping;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.RequestParam;
    import org.springframework.web.servlet.mvc.support.RedirectAttributes;
    import proyecto.sistema.inventario.Inventario.Model.Usuario;
    import proyecto.sistema.inventario.Inventario.Repository.UsuarioRepository;
    
    @Controller
    @RequestMapping("/perfil")
    public class PerfilController {
    
        @Autowired
        private UsuarioRepository usuarioRepository;
    
        @Autowired
        private BCryptPasswordEncoder passwordEncoder;
    
        // Obtener el email del usuario autenticado
        private String getEmailUsuarioActual() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            return authentication.getName();
        }
    
        // Mostrar perfil del usuario actual
        @GetMapping
        public String verPerfil(Model model) {
            String email = getEmailUsuarioActual();
            Usuario usuario = usuarioRepository.findByEmail(email);
    
            if (usuario == null) {
                return "redirect:/login";
            }
    
            model.addAttribute("usuario", usuario);
    
            // Obtener el rol para mostrarlo
            String rol = usuario.getRoles().isEmpty() ? "USER" :
                    usuario.getRoles().iterator().next().getNombre()
                            .replace("ROLE_", "");
            model.addAttribute("rol", rol);
    
            return "perfil";
        }
    
        // Actualizar perfil
        @PostMapping("/actualizar")
        public String actualizarPerfil(@RequestParam String nombre,
                                       @RequestParam String apellido,
                                       @RequestParam String email,
                                       @RequestParam(required = false) String passwordActual,
                                       @RequestParam(required = false) String passwordNueva,
                                       @RequestParam(required = false) String passwordConfirmar,
                                       RedirectAttributes redirectAttributes) {
            try {
                String emailActual = getEmailUsuarioActual();
                Usuario usuario = usuarioRepository.findByEmail(emailActual);
    
                if (usuario == null) {
                    redirectAttributes.addFlashAttribute("error", "Usuario no encontrado");
                    return "redirect:/login";
                }
    
                // Actualizar datos básicos
                usuario.setNombre(nombre);
                usuario.setApellido(apellido);
    
                // Verificar si el nuevo email ya está en uso (por otro usuario)
                if (!email.equals(emailActual)) {
                    Usuario existente = usuarioRepository.findByEmail(email);
                    if (existente != null) {
                        redirectAttributes.addFlashAttribute("error",
                                "El email ya está en uso por otro usuario");
                        return "redirect:/perfil";
                    }
                    usuario.setEmail(email);
                }
    
                // Cambiar contraseña si se proporcionó
                if (passwordNueva != null && !passwordNueva.isEmpty()) {
                    // Validar contraseña actual
                    if (passwordActual == null || passwordActual.isEmpty()) {
                        redirectAttributes.addFlashAttribute("error",
                                "Debes ingresar tu contraseña actual para cambiarla");
                        return "redirect:/perfil";
                    }
    
                    if (!passwordEncoder.matches(passwordActual, usuario.getPassword())) {
                        redirectAttributes.addFlashAttribute("error",
                                "La contraseña actual es incorrecta");
                        return "redirect:/perfil";
                    }
    
                    // Validar que las contraseñas nuevas coincidan
                    if (!passwordNueva.equals(passwordConfirmar)) {
                        redirectAttributes.addFlashAttribute("error",
                                "Las contraseñas nuevas no coinciden");
                        return "redirect:/perfil";
                    }
    
                    // Validar longitud mínima
                    if (passwordNueva.length() < 6) {
                        redirectAttributes.addFlashAttribute("error",
                                "La contraseña debe tener al menos 6 caracteres");
                        return "redirect:/perfil";
                    }
    
                    usuario.setPassword(passwordEncoder.encode(passwordNueva));
                }
    
                usuarioRepository.save(usuario);
    
                redirectAttributes.addFlashAttribute("success",
                        "Perfil actualizado exitosamente");
    
                // Si cambió el email, debe volver a iniciar sesión
                if (!email.equals(emailActual)) {
                    redirectAttributes.addFlashAttribute("info",
                            "Has cambiado tu email. Por favor, inicia sesión nuevamente");
                    return "redirect:/logout";
                }
    
                return "redirect:/perfil";
    
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("error",
                        "Error al actualizar perfil: " + e.getMessage());
                return "redirect:/perfil";
            }
        }
    }