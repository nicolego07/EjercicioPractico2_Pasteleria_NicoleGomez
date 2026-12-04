package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.dto.RegistroForm;

public interface RegistroService {

    void registrar(RegistroForm formulario);

    boolean activar(String token);
}