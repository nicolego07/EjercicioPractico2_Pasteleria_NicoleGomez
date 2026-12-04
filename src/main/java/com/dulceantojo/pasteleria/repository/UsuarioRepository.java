package com.dulceantojo.pasteleria.repository;

import com.dulceantojo.pasteleria.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    @EntityGraph(attributePaths = "roles")
    Optional<Usuario> findByUsername(String username);
    boolean existsByUsername(String username);

boolean existsByCorreo(String correo);

Optional<Usuario> findByTokenActivacion(String tokenActivacion);
@EntityGraph(attributePaths = "roles")
List<Usuario> findAllByOrderByUsernameAsc();
}