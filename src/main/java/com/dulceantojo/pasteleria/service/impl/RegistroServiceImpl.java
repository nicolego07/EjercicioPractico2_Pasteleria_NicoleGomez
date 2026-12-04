package com.dulceantojo.pasteleria.service.impl;

import com.dulceantojo.pasteleria.domain.Usuario;
import com.dulceantojo.pasteleria.dto.RegistroForm;
import com.dulceantojo.pasteleria.repository.RolRepository;
import com.dulceantojo.pasteleria.repository.UsuarioRepository;
import com.dulceantojo.pasteleria.service.RegistroService;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroServiceImpl implements RegistroService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final String urlBase;
    private final String remitente;

    public RegistroServiceImpl(UsuarioRepository usuarioRepository,
                               RolRepository rolRepository,
                               PasswordEncoder passwordEncoder,
                               JavaMailSender mailSender,
                               @Value("${app.url-base}") String urlBase,
                               @Value("${spring.mail.username}") String remitente) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.urlBase = urlBase;
        this.remitente = remitente;
    }

    @Override
    @Transactional
    public void registrar(RegistroForm formulario) {
        String username = formulario.username().trim();
        String correo = formulario.correo().trim();

        if (usuarioRepository.existsByUsername(username)
                || usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("El usuario o correo ya está registrado.");
        }

        if (formulario.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La contraseña es demasiado larga para BCrypt.");
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPassword(passwordEncoder.encode(formulario.password()));
        usuario.setNombre(formulario.nombre().trim());
        usuario.setApellidos(formulario.apellidos().trim());
        usuario.setCorreo(correo);
        usuario.setActivo(false);
        usuario.setTokenActivacion(UUID.randomUUID().toString());
        usuario.getRoles().add(rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new IllegalStateException("Falta el rol CLIENTE.")));

        usuarioRepository.saveAndFlush(usuario);

        String enlace = urlBase + "/registro/activar?token=" + usuario.getTokenActivacion();

        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(correo);
        mensaje.setSubject("Activá tu cuenta en Dulce Antojo");
        mensaje.setText("Hola, " + usuario.getNombre() + ".\n\n"
                + "Abrí este enlace para activar tu cuenta:\n" + enlace);

        mailSender.send(mensaje);
    }

    @Override
    @Transactional
    public boolean activar(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        return usuarioRepository.findByTokenActivacion(token)
                .map(usuario -> {
                    usuario.setActivo(true);
                    usuario.setTokenActivacion(null);
                    return true;
                })
                .orElse(false);
    }
}