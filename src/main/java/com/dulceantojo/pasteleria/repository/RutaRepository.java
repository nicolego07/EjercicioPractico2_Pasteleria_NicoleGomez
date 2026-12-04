package com.dulceantojo.pasteleria.repository;

import com.dulceantojo.pasteleria.domain.Ruta;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RutaRepository extends JpaRepository<Ruta, Integer> {

    @EntityGraph(attributePaths = "rol")
    List<Ruta> findAllByOrderByIdRutaAsc();
}