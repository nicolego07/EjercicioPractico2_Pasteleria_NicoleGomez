package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.Postre;
import java.util.List;
import java.math.BigDecimal;
import com.dulceantojo.pasteleria.repository.VentaPorPostre;


public interface PostreService {

    List<Postre> listarActivos();

    List<Postre> listarActivosPorCategoria(Integer idCategoria);
    List<Postre> buscarPorRangoDePrecio(BigDecimal minimo, BigDecimal maximo);
    List<VentaPorPostre> obtenerReporteVentas();
    List<Postre> listarTodos();

Postre buscar(Integer id);

void guardar(Postre datos, Integer idCategoria);

void eliminar(Integer id);
}