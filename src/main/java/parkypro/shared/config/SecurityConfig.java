package parkypro.shared.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import parkypro.shared.security.UsuarioDetailService;

@Configuration
public class SecurityConfig {

    @Bean // acepta contraseñas en BCrypt o en texto plano (ver ClaveFlexibleEncoder)
    public PasswordEncoder passwordEncoder() {
        return new ClaveFlexibleEncoder();
    }

    @Bean // compara las contraseñas
    public DaoAuthenticationProvider authenticationProvider(
            UsuarioDetailService usuarioDetailService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(usuarioDetailService);
        authProvider.setPasswordEncoder(passwordEncoder);
        // Si la clave estaba en texto plano, al entrar se guarda en BCrypt
        authProvider.setUserDetailsPasswordService(usuarioDetailService);
        return authProvider;
    }

    @Bean // reglas de seguridad
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            DaoAuthenticationProvider authenticationProvider) throws Exception {

        http.authenticationProvider(authenticationProvider);

        http.authorizeHttpRequests(auth -> auth
                // se puede ver sin iniciar sesión
                .requestMatchers("/css/**", "/js/**", "/img/**", "/login", "/error").permitAll()
                .requestMatchers("/").permitAll()
                // "Crear cuenta" de clientes (módulo cliente: RegistroController)
                .requestMatchers("/registro").permitAll()

                // módulo cliente: solo el rol CLIENTE
                .requestMatchers("/cliente/**").hasRole("CLIENTE")

                // todo lo demás es el módulo control: solo el personal
                .anyRequest().hasAnyRole("ADMINISTRADOR", "CONTROLADOR"));

        http.formLogin(form -> form
                .loginPage("/login")
                // después de iniciar sesión, cada rol va a su módulo
                .successHandler((request, response, authentication) -> {
                    boolean esCliente = authentication.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"));
                    String destino = esCliente ? "/cliente/reservas" : "/reservas/nueva";
                    response.sendRedirect(request.getContextPath() + destino);
                })
                .permitAll());

        // El cierre de sesión es por POST (con token CSRF): ver el botón en el encabezado
        http.logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll());

        return http.build();
    }
}
