package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.CategoriaPostre;
import java.util.List;

public interface CategoriaPostreService {

    List<CategoriaPostre> listar();
    CategoriaPostre buscar(Integer id);

void guardar(CategoriaPostre datos);

void eliminar(Integer id);
}