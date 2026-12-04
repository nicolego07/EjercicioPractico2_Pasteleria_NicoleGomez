package com.dulceantojo.pasteleria.repository;

import com.dulceantojo.pasteleria.domain.CategoriaPostre;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaPostreRepository
        extends JpaRepository<CategoriaPostre, Integer> {
}