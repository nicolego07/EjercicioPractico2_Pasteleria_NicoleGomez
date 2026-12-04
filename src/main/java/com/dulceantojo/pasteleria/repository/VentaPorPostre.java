package com.dulceantojo.pasteleria.repository;

import java.math.BigDecimal;

public interface VentaPorPostre {

    String getNombre();

    Long getUnidadesVendidas();

    BigDecimal getMontoTotal();
}