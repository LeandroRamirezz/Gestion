package proyecto.sistema.inventario.Inventario.Security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import proyecto.sistema.inventario.Inventario.service.UsuarioServices;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private UsuarioServices usuarioServices;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Bean
    static public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider auth = new DaoAuthenticationProvider();
        auth.setUserDetailsService(usuarioServices);
        auth.setPasswordEncoder(passwordEncoder());
        return auth;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // ============================================
    // CONFIGURACIÓN 1: API REST con JWT (Prioridad alta)
    // ============================================
    @Bean
    @Order(1)
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/user/**").hasAnyRole("USER", "ADMIN")
                        .anyRequest().authenticated()
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ============================================
    // CONFIGURACIÓN 2: Aplicación WEB con Sesiones (Prioridad baja)
    // ============================================
    @Bean
    @Order(2)
    public SecurityFilterChain webFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/**")
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authorize -> authorize
                        // Rutas públicas
                        .requestMatchers("/registro**", "/js/**", "/styles/**", "/img/**", "/login").permitAll()

                        // ===== RUTAS DE ADMINISTRACIÓN DE USUARIOS - Solo ADMIN =====
                        .requestMatchers("/admin/usuarios/**").hasRole("ADMIN")

                        // ===== RUTA DE PERFIL - Todos los autenticados =====
                        .requestMatchers("/perfil", "/perfil/**").authenticated()
                        .requestMatchers("/categorias/buscar").hasAnyRole("USER", "ADMIN")

                        // ===== RUTAS DE CATEGORÍAS - Solo ADMIN =====
                        .requestMatchers(
                                "/categorias/crear",
                                "/categorias/editar/**"
                        ).hasRole("ADMIN")
                        .requestMatchers(
                                new AntPathRequestMatcher("/categorias/{id}", "GET")
                        ).hasRole("ADMIN")

                        // ===== RUTAS DE PROVEEDORES - Solo ADMIN =====
                        .requestMatchers(
                                "/proveedores/crear",
                                "/proveedores/editar/**"
                        ).hasRole("ADMIN")
                        .requestMatchers(
                                new AntPathRequestMatcher("/proveedores/{id}", "GET")
                        ).hasRole("ADMIN")

                        // ===== RUTAS DE PRODUCTOS =====
                        .requestMatchers("/productos/buscar").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(
                                "/productos/crear",
                                "/productos/editar/**"
                        ).hasAnyRole("USER", "ADMIN")
                        .requestMatchers(
                                new AntPathRequestMatcher("/productos/{id}", "GET"),
                                new AntPathRequestMatcher("/productos/{id}", "POST")
                        ).hasRole("ADMIN")

                        // ===== RUTAS DE COMPRAS - Solo ADMIN =====
                        .requestMatchers("/compras", "/compras/**").hasRole("ADMIN")

                        // ===== RUTAS DE REPORTES - Solo ADMIN =====
                        .requestMatchers("/reportes", "/reportes/**").hasRole("ADMIN")

                        // ===== RUTAS DE SOLO LECTURA - Todos autenticados =====
                        .requestMatchers(
                                "/home",
                                "/productos",
                                "/categorias",
                                "/proveedores",
                                "/proveedores/buscar"
                        ).authenticated()

                        // Cualquier otra ruta requiere autenticación
                        .anyRequest().authenticated()
                )
                .formLogin(formLogin -> formLogin
                        .loginPage("/login")
                        .defaultSuccessUrl("/home", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .maximumSessions(1)
                );

        return http.build();
    }
}