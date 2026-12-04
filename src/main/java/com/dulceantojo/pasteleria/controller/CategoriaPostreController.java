package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.domain.CategoriaPostre;
import com.dulceantojo.pasteleria.service.CategoriaPostreService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
public class CategoriaPostreController {

    private final CategoriaPostreService categoriaService;

    public CategoriaPostreController(CategoriaPostreService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping("/listado")
    public String listado(@RequestParam(name = "editar", required = false) Integer editar,
                          Model model) {
        model.addAttribute("categorias", categoriaService.listar());
        if (!model.containsAttribute("categoria")) {
            model.addAttribute("categoria", editar == null
                    ? new CategoriaPostre()
                    : categoriaService.buscar(editar));
        }
        return "categorias/listado";
    }

    @InitBinder("categoria")
    public void configurarFormulario(org.springframework.web.bind.WebDataBinder binder) {
        binder.setAllowedFields("idCategoria", "nombre", "descripcion", "activo");
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("categoria") CategoriaPostre categoria,
                          RedirectAttributes redirect) {
        String nombre = categoria.getNombre();
        String descripcion = categoria.getDescripcion();

        if (nombre == null || nombre.isBlank() || nombre.trim().length() > 40
                || (descripcion != null && descripcion.length() > 150)) {
            redirect.addFlashAttribute("error", "Ingresá un nombre de hasta 40 caracteres "
                    + "y una descripción de hasta 150 caracteres.");
            redirect.addFlashAttribute("categoria", categoria);
        } else {
            try {
                categoriaService.guardar(categoria);
                redirect.addFlashAttribute("mensaje", "Categoría guardada.");
            } catch (DataIntegrityViolationException e) {
                redirect.addFlashAttribute("error", "Ya existe una categoría con ese nombre.");
                redirect.addFlashAttribute("categoria", categoria);
            }
        }

        return "redirect:/categorias/listado";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable("id") Integer id, RedirectAttributes redirect) {
        try {
            categoriaService.eliminar(id);
            redirect.addFlashAttribute("mensaje", "Categoría eliminada.");
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error",
                    "La categoría tiene postres asociados. Podés desactivarla desde Editar.");
        }

        return "redirect:/categorias/listado";
    }
}