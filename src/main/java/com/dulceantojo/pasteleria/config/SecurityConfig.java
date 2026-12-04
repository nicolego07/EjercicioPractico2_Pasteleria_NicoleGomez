package com.dulceantojo.pasteleria.config;

import com.dulceantojo.pasteleria.domain.Rol;
import com.dulceantojo.pasteleria.domain.Ruta;
import com.dulceantojo.pasteleria.repository.RutaRepository;
import com.dulceantojo.pasteleria.repository.UsuarioRepository;
import java.util.Comparator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository usuarioRepository) {
        return username -> usuarioRepository.findByUsername(username)
                .map(usuario -> User.withUsername(usuario.getUsername())
                        .password(usuario.getPassword())
                        .disabled(!usuario.isActivo())
                        .roles(usuario.getRoles().stream()
                                .map(Rol::getNombre)
                                .toArray(String[]::new))
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            RutaRepository rutaRepository) throws Exception {

        var reglas = rutaRepository.findAllByOrderByIdRutaAsc().stream()
                .sorted(Comparator.comparing(
                        (Ruta regla) -> regla.getRuta().contains("*")))
                .toList();

        http.authorizeHttpRequests(acceso -> {
            for (Ruta regla : reglas) {
                var ruta = acceso.requestMatchers(regla.getRuta());

                if (!regla.isRequiereRol()) {
                    ruta.permitAll();
                } else if (regla.getRol() != null) {
                    ruta.hasRole(regla.getRol().getNombre());
                } else {
                    ruta.denyAll();
                }
            }

            acceso.anyRequest().denyAll();
        });

        http.formLogin(login -> login
        .loginPage("/login")
        .loginProcessingUrl("/login")
        .defaultSuccessUrl("/postres/catalogo", true)
        .failureUrl("/login?error"));

http.exceptionHandling(errores -> errores
        .accessDeniedPage("/acceso_denegado"));
        http.logout(Customizer.withDefaults());

        return http.build();
    }
}