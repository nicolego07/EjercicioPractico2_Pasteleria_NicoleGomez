package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.domain.Parametro;
import com.dulceantojo.pasteleria.service.ParametroService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/parametros")
public class ParametroController {

    private final ParametroService parametroService;

    public ParametroController(ParametroService parametroService) {
        this.parametroService = parametroService;
    }

    @GetMapping("/listado")
    public String listado(@RequestParam(name = "editar", required = false) Integer editar,
                          Model model) {
        model.addAttribute("parametros", parametroService.listar());
        model.addAttribute("parametro", editar == null
                ? new Parametro() : parametroService.buscar(editar));
        return "parametros/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam(name = "idParametro", required = false) Integer id,
                          @RequestParam("clave") String clave,
                          @RequestParam("valor") String valor,
                          @RequestParam(name = "descripcion", defaultValue = "") String descripcion,
                          RedirectAttributes redirect) {
        try {
            parametroService.guardar(id, clave, valor, descripcion);
            redirect.addFlashAttribute("mensaje", "Parámetro guardado.");
            return "redirect:/parametros/listado";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error", "Ya existe un parámetro con esa clave.");
        }

        if (id != null) {
            redirect.addAttribute("editar", id);
        }
        return "redirect:/parametros/listado";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable("id") Integer id, RedirectAttributes redirect) {
        try {
            parametroService.eliminar(id);
            redirect.addFlashAttribute("mensaje", "Parámetro eliminado.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/parametros/listado";
    }
}