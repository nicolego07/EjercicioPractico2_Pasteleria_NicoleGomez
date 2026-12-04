package com.dulceantojo.pasteleria.service;

import java.math.BigDecimal;
import com.dulceantojo.pasteleria.domain.Parametro;
import java.util.List;

public interface ParametroService {

    BigDecimal obtenerIvaPorcentaje();

    BigDecimal obtenerCostoEnvio();
    List<Parametro> listar();

Parametro buscar(Integer id);

void guardar(Integer id, String clave, String valor, String descripcion);

void eliminar(Integer id);
}