package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.service.PedidoService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping("/pedidos/mis-pedidos")
    public String misPedidos(@RequestParam(name = "ver", required = false) Integer ver,
                             Principal principal, Model model) {
        String username = principal.getName();
        model.addAttribute("pedidos", pedidoService.listarDelUsuario(username));

        if (ver != null) {
            model.addAttribute("pedido", pedidoService.buscarDelUsuario(ver, username));
        }

        return "pedidos/mis-pedidos";
    }
}