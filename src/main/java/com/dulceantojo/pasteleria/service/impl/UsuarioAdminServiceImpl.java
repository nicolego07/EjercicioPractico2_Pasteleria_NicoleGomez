package com.dulceantojo.pasteleria.service.impl;

import com.dulceantojo.pasteleria.domain.Usuario;
import com.dulceantojo.pasteleria.repository.UsuarioRepository;
import com.dulceantojo.pasteleria.service.UsuarioAdminService;
import java.util.List;
import org.springframework.stereotype.Service;
import com.dulceantojo.pasteleria.domain.Rol;
import com.dulceantojo.pasteleria.repository.RolRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioAdminServiceImpl implements UsuarioAdminService {

    private final UsuarioRepository usuarioRepository;

private final RolRepository rolRepository;

public UsuarioAdminServiceImpl(UsuarioRepository usuarioRepository,
                               RolRepository rolRepository) {
    this.usuarioRepository = usuarioRepository;
    this.rolRepository = rolRepository;
}

    @Override
    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByUsernameAsc();
    }
    @Override
@Transactional(readOnly = true)
public Usuario buscar(Integer id) {
    Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    usuario.getRoles().size();
    return usuario;
}

@Override
public List<Rol> listarRoles() {
    return rolRepository.findAll(Sort.by("nombre"));
}

@Override
@Transactional
public void actualizar(Integer id, String nombre, String apellidos, String correo,
                       boolean activo, List<Integer> idsRoles, String administrador) {
    Usuario usuario = buscar(id);
    List<Rol> roles = rolRepository.findAllById(idsRoles);
    
}

@Override
@Transactional
public void eliminar(Integer id, String administrador) {
    Usuario usuario = buscar(id);

    if (usuario.getUsername().equals(administrador)) {
        throw new IllegalArgumentException("No podés eliminar tu propia cuenta.");
    }

    usuarioRepository.delete(usuario);
}}