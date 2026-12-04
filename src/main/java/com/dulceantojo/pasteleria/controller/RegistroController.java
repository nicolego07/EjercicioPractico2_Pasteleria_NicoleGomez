package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.dto.RegistroForm;
import com.dulceantojo.pasteleria.service.RegistroService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final RegistroService registroService;

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }

    @GetMapping
    public String formulario(Model model) {
        model.addAttribute("registro", new RegistroForm("", "", "", "", ""));
        return "registro";
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("registro") RegistroForm formulario,
                            BindingResult errores, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return "registro";
        }

        try {
            registroService.registrar(formulario);
        } catch (IllegalArgumentException e) {
            errores.reject("registro.invalido", e.getMessage());
            return "registro";
        } catch (DataIntegrityViolationException e) {
            errores.reject("registro.duplicado", "El usuario o correo ya está registrado.");
            return "registro";
        } catch (MailException e) {
                e.printStackTrace();
    errores.reject("registro.correo",
            "No se pudo enviar el correo de activación. Intentá de nuevo.");
    return "registro";

        }

        redirect.addFlashAttribute("mensaje",
                "Revisá tu correo para activar tu cuenta antes de iniciar sesión.");
        return "redirect:/login";
    }

    @GetMapping("/activar")
    public String activar(@RequestParam(name = "token", required = false) String token,
                          RedirectAttributes redirect) {
        if (registroService.activar(token)) {
            redirect.addFlashAttribute("mensaje", "Cuenta activada. Ya podés iniciar sesión.");
        } else {
            redirect.addFlashAttribute("errorActivacion",
                    "El enlace de activación es inválido o ya fue utilizado.");
        }
        return "redirect:/login";
    }
}