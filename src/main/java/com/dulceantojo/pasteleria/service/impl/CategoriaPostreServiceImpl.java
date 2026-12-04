package com.dulceantojo.pasteleria.service.impl;

import com.dulceantojo.pasteleria.domain.CategoriaPostre;
import com.dulceantojo.pasteleria.repository.CategoriaPostreRepository;
import com.dulceantojo.pasteleria.service.CategoriaPostreService;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CategoriaPostreServiceImpl implements CategoriaPostreService {

    private final CategoriaPostreRepository categoriaRepository;

    public CategoriaPostreServiceImpl(CategoriaPostreRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public List<CategoriaPostre> listar() {
        return categoriaRepository.findAll(Sort.by("nombre"));
    }
    @Override
public CategoriaPostre buscar(Integer id) {
    return categoriaRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Categoría no encontrada"));
}

@Override
@Transactional
public void guardar(CategoriaPostre datos) {
    CategoriaPostre categoria = datos.getIdCategoria() == null
            ? new CategoriaPostre()
            : buscar(datos.getIdCategoria());

    categoria.setNombre(datos.getNombre().trim());
    categoria.setDescripcion(datos.getDescripcion());
    categoria.setActivo(datos.isActivo());

    categoriaRepository.save(categoria);
}

@Override
@Transactional
public void eliminar(Integer id) {
    categoriaRepository.delete(buscar(id));
}
}