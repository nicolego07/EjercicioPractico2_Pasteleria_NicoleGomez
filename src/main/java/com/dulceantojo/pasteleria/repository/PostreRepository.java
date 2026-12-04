package com.dulceantojo.pasteleria.repository;

import com.dulceantojo.pasteleria.domain.Postre;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;


public interface PostreRepository extends JpaRepository<Postre, Integer> {

    List<Postre> findByCategoria_IdCategoriaAndActivoTrueOrderByNombreAsc(
            Integer idCategoria);
    List<Postre> findByActivoTrueOrderByNombreAsc();
    @Query("""
        SELECT p FROM Postre p
        WHERE p.existencias > 0
          AND p.precio BETWEEN :minimo AND :maximo
        ORDER BY p.precio ASC, p.nombre ASC
        """)
List<Postre> buscarPorRangoDePrecio(
        @Param("minimo") BigDecimal minimo,
        @Param("maximo") BigDecimal maximo);
@Query(value = """
        SELECT p.nombre AS nombre,
               SUM(d.cantidad) AS unidadesVendidas,
               SUM(d.cantidad * d.precio_historico) AS montoTotal
        FROM detalle_pedido d
        JOIN postre p ON p.id_postre = d.id_postre
        JOIN pedido pe ON pe.id_pedido = d.id_pedido
        WHERE pe.estado IN ('Activo', 'Pagado')
        GROUP BY p.id_postre, p.nombre
        ORDER BY p.nombre ASC
        """, nativeQuery = true)
List<VentaPorPostre> obtenerReporteVentas();
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT p FROM Postre p WHERE p.idPostre = :id")
Optional<Postre> buscarParaPedido(@Param("id") Integer id);
}

