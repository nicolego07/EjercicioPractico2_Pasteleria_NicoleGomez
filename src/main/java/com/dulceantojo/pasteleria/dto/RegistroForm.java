package com.dulceantojo.pasteleria.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroForm(
        @NotBlank @Size(max = 30) String username,
        @NotBlank @Size(min = 8, max = 64) String password,
        @NotBlank @Size(max = 40) String nombre,
        @NotBlank @Size(max = 60) String apellidos,
        @NotBlank @Email @Size(max = 75) String correo
) {
}