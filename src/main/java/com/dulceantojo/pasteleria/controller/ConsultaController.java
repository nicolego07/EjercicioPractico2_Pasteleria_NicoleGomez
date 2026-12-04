package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.service.CategoriaPostreService;
import com.dulceantojo.pasteleria.service.PostreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.math.BigDecimal;

@Controller
public class ConsultaController {

    private final CategoriaPostreService categoriaService;
    private final PostreService postreService;

    public ConsultaController(CategoriaPostreService categoriaService,
                              PostreService postreService) {
        this.categoriaService = categoriaService;
        this.postreService = postreService;
    }

@GetMapping("/consultas/postres")
public String consultarPostres(
        @RequestParam(name = "idCategoria", required = false) Integer idCategoria,
        @RequestParam(name = "minimo", required = false) BigDecimal minimo,
        @RequestParam(name = "maximo", required = false) BigDecimal maximo,
        Model model) {

    model.addAttribute("categorias", categoriaService.listar());
    model.addAttribute("idCategoria", idCategoria);

    if (idCategoria != null) {
        model.addAttribute("resultados",
                postreService.listarActivosPorCategoria(idCategoria));
    }

    model.addAttribute("minimo", minimo);
    model.addAttribute("maximo", maximo);

    if (minimo != null || maximo != null) {
        if (minimo == null || maximo == null
                || minimo.signum() < 0 || minimo.compareTo(maximo) > 0) {
            model.addAttribute("errorPrecio",
                    "Ingresá un rango válido. El mínimo debe ser mayor o igual a cero "
                    + "y menor o igual al máximo.");
        } else {
            model.addAttribute("resultadosPrecio",
                    postreService.buscarPorRangoDePrecio(minimo, maximo));
        }
    }

    return "consultas/postres";
}

@GetMapping("/consultas/reporte")
public String reporte(
        @RequestParam(name = "generar", defaultValue = "false") boolean generar,
        Model model) {

    if (generar) {
        model.addAttribute("ventas", postreService.obtenerReporteVentas());
    }

    return "consultas/reporte";
}
}