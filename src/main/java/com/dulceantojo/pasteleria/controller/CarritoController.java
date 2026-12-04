package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.service.CarritoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping("/ver")
    public String ver(Model model) {
        model.addAttribute("resumen", carritoService.resumen());
        return "carrito/ver";
    }

    @PostMapping("/agregar/{id}")
    public String agregar(@PathVariable("id") Integer id, RedirectAttributes redirect) {
        try {
            carritoService.agregar(id);
            redirect.addFlashAttribute("mensaje", "Postre agregado al carrito.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/carrito/ver";
    }

    @PostMapping("/cantidad/{id}")
    public String cambiarCantidad(@PathVariable("id") Integer id,
                                  @RequestParam("cantidad") int cantidad,
                                  RedirectAttributes redirect) {
        try {
            carritoService.cambiarCantidad(id, cantidad);
            redirect.addFlashAttribute("mensaje", "Cantidad actualizada.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/carrito/ver";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable("id") Integer id, RedirectAttributes redirect) {
        carritoService.eliminar(id);
        redirect.addFlashAttribute("mensaje", "Postre eliminado del carrito.");
        return "redirect:/carrito/ver";
    }
    
    @PostMapping("/confirmar")
public String confirmar(Principal principal, RedirectAttributes redirect) {
    try {
        Integer idPedido = carritoService.confirmar(principal.getName());
        redirect.addFlashAttribute("mensaje", "Pedido confirmado.");
        return "redirect:/pedidos/mis-pedidos?ver=" + idPedido;
    } catch (IllegalArgumentException e) {
        redirect.addFlashAttribute("error", e.getMessage());
        return "redirect:/carrito/ver";
    }
}
}