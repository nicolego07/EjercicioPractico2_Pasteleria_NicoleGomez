package com.dulceantojo.pasteleria.service.impl;

import com.dulceantojo.pasteleria.domain.Postre;
import com.dulceantojo.pasteleria.repository.PostreRepository;
import com.dulceantojo.pasteleria.service.PostreService;
import java.util.List;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import com.dulceantojo.pasteleria.repository.VentaPorPostre;
import com.dulceantojo.pasteleria.service.CategoriaPostreService;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PostreServiceImpl implements PostreService {

    private final PostreRepository postreRepository;

private final CategoriaPostreService categoriaService;

public PostreServiceImpl(PostreRepository postreRepository,
                         CategoriaPostreService categoriaService) {
    this.postreRepository = postreRepository;
    this.categoriaService = categoriaService;
}

    @Override
    public List<Postre> listarActivos() {
        return postreRepository.findByActivoTrueOrderByNombreAsc();
    }

    @Override
    public List<Postre> listarActivosPorCategoria(Integer idCategoria) {
        return postreRepository
                .findByCategoria_IdCategoriaAndActivoTrueOrderByNombreAsc(idCategoria);
    }
    @Override
public List<Postre> buscarPorRangoDePrecio(BigDecimal minimo, BigDecimal maximo) {
    return postreRepository.buscarPorRangoDePrecio(minimo, maximo);
}

@Override
public List<VentaPorPostre> obtenerReporteVentas() {
    return postreRepository.obtenerReporteVentas();
}
@Override
public List<Postre> listarTodos() {
    return postreRepository.findAll(
            org.springframework.data.domain.Sort.by("nombre"));
}

@Override
public Postre buscar(Integer id) {
    return postreRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Postre no encontrado"));
}

@Override
@Transactional
public void guardar(Postre datos, Integer idCategoria) {
    Postre postre = datos.getIdPostre() == null
            ? new Postre()
            : buscar(datos.getIdPostre());

    postre.setCategoria(categoriaService.buscar(idCategoria));
    postre.setNombre(datos.getNombre().trim());
    postre.setDescripcion(datos.getDescripcion());
    postre.setPrecio(datos.getPrecio());
    postre.setExistencias(datos.getExistencias());
    postre.setActivo(datos.isActivo());

    postreRepository.save(postre);
}

@Override
@Transactional
public void eliminar(Integer id) {
    postreRepository.delete(buscar(id));
}
}