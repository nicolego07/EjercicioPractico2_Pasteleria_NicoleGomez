package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.Usuario;
import java.util.List;
import com.dulceantojo.pasteleria.domain.Rol;

public interface UsuarioAdminService {

    List<Usuario> listar();
    Usuario buscar(Integer id);

List<Rol> listarRoles();

void actualizar(Integer id, String nombre, String apellidos, String correo,
                boolean activo, List<Integer> idsRoles, String administrador);
void eliminar(Integer id, String administrador);
}