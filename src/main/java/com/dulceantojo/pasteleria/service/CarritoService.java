package com.dulceantojo.pasteleria.service;

import java.math.BigDecimal;
import java.util.List;

public interface CarritoService {
    Integer confirmar(String username);
    void agregar(Integer idPostre);

    void cambiarCantidad(Integer idPostre, int cantidad);

    void eliminar(Integer idPostre);

    Resumen resumen();

    record Linea(Integer idPostre, String nombre, BigDecimal precio,
                 int cantidad, BigDecimal importe) {
    }

    record Resumen(List<Linea> lineas, BigDecimal subtotal, BigDecimal impuesto,
                   BigDecimal envio, BigDecimal total) {
    }
}