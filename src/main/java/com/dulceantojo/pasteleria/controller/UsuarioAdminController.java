package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.service.UsuarioAdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.security.Principal;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UsuarioAdminController {

    private final UsuarioAdminService usuarioService;

    public UsuarioAdminController(UsuarioAdminService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/usuarios/listado")
    public String listado(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        return "usuarios/listado";
    }
    @GetMapping("/usuarios/editar/{id}")
public String editar(@PathVariable("id") Integer id, Model model) {
    var usuario = usuarioService.buscar(id);
    model.addAttribute("usuario", usuario);
    model.addAttribute("roles", usuarioService.listarRoles());
    model.addAttribute("rolesActuales", usuario.getRoles().stream()
            .map(rol -> rol.getIdRol())
            .toList());
    return "usuarios/editar";
}

@PostMapping("/usuarios/editar/{id}")
public String guardar(@PathVariable("id") Integer id,
                      @RequestParam("nombre") String nombre,
                      @RequestParam("apellidos") String apellidos,
                      @RequestParam("correo") String correo,
                      @RequestParam(name = "activo", defaultValue = "false") boolean activo,
                      @RequestParam(name = "roles", required = false) List<Integer> roles,
                      Principal principal, RedirectAttributes redirect) {
    nombre = nombre.trim();
    apellidos = apellidos.trim();
    correo = correo.trim();

    if (nombre.isEmpty() || nombre.length() > 40
            || apellidos.isEmpty() || apellidos.length() > 60
            || correo.length() > 75 || !correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
        redirect.addFlashAttribute("error", "Revisá el nombre, los apellidos y el correo.");
        return "redirect:/usuarios/editar/" + id;
    }

    try {
        usuarioService.actualizar(id, nombre, apellidos, correo, activo,
                roles == null ? List.of() : roles, principal.getName());
    } catch (IllegalArgumentException e) {
        redirect.addFlashAttribute("error", e.getMessage());
        return "redirect:/usuarios/editar/" + id;
    } catch (DataIntegrityViolationException e) {
        redirect.addFlashAttribute("error", "No se pudo guardar el correo. Revisá si ya está en uso.");
        return "redirect:/usuarios/editar/" + id;
    }

    redirect.addFlashAttribute("mensaje", "Usuario actualizado.");
    return "redirect:/usuarios/listado";
}

@PostMapping("/usuarios/eliminar/{id}")
public String eliminar(@PathVariable("id") Integer id,
                       Principal principal, RedirectAttributes redirect) {
    try {
        usuarioService.eliminar(id, principal.getName());
        redirect.addFlashAttribute("mensaje", "Usuario eliminado.");
    } catch (IllegalArgumentException e) {
        redirect.addFlashAttribute("error", e.getMessage());
    } catch (DataIntegrityViolationException e) {
        redirect.addFlashAttribute("error",
                "La cuenta tiene registros asociados. Podés desactivarla desde Editar.");
    }

    return "redirect:/usuarios/listado";
}
}
