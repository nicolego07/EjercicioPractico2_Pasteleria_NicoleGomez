package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.service.PostreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.dulceantojo.pasteleria.domain.Postre;
import com.dulceantojo.pasteleria.service.CategoriaPostreService;
import java.math.BigDecimal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PostreController {

    private final PostreService postreService;

private final CategoriaPostreService categoriaService;

public PostreController(PostreService postreService,
                        CategoriaPostreService categoriaService) {
    this.postreService = postreService;
    this.categoriaService = categoriaService;
}

    @GetMapping("/postres/catalogo")
    public String catalogo(Model model) {
        model.addAttribute("postres", postreService.listarActivos());
        return "postres/catalogo";
    }
    
    @GetMapping("/postres/listado")
public String listado(@RequestParam(name = "editar", required = false) Integer editar,
                      Model model) {
    model.addAttribute("postres", postreService.listarTodos());
    model.addAttribute("categorias", categoriaService.listar());

    if (!model.containsAttribute("postre")) {
        Postre postre = editar == null ? new Postre() : postreService.buscar(editar);
        model.addAttribute("postre", postre);
        if (editar != null) {
            model.addAttribute("idCategoria", postre.getCategoria().getIdCategoria());
        }
    }

    return "postres/listado";
}

@InitBinder("postre")
public void configurarFormulario(WebDataBinder binder) {
    binder.setAllowedFields("idPostre", "nombre", "descripcion", "precio",
            "existencias", "activo");
}

@PostMapping("/postres/guardar")
public String guardar(@ModelAttribute("postre") Postre postre,
                      @RequestParam(name = "idCategoria", required = false) Integer idCategoria,
                      RedirectAttributes redirect) {
    String nombre = postre.getNombre();
    String descripcion = postre.getDescripcion();
    BigDecimal precio = postre.getPrecio();

    if (idCategoria == null || nombre == null || nombre.isBlank()
            || nombre.trim().length() > 60
            || (descripcion != null && descripcion.length() > 200)
            || precio == null || precio.signum() <= 0 || precio.scale() > 2
            || precio.compareTo(new BigDecimal("99999999.99")) > 0
            || postre.getExistencias() < 0) {
        redirect.addFlashAttribute("error",
                "Revisá la categoría, el nombre, el precio y las existencias.");
        redirect.addFlashAttribute("postre", postre);
        redirect.addFlashAttribute("idCategoria", idCategoria);
    } else {
        postreService.guardar(postre, idCategoria);
        redirect.addFlashAttribute("mensaje", "Postre guardado.");
    }

    return "redirect:/postres/listado";
}

@PostMapping("/postres/eliminar/{id}")
public String eliminar(@PathVariable("id") Integer id, RedirectAttributes redirect) {
    try {
        postreService.eliminar(id);
        redirect.addFlashAttribute("mensaje", "Postre eliminado.");
    } catch (DataIntegrityViolationException e) {
        redirect.addFlashAttribute("error",
                "El postre tiene pedidos asociados. Podés desactivarlo desde Editar.");
    }

    return "redirect:/postres/listado";
}
}