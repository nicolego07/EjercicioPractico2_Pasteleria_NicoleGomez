package com.dulceantojo.pasteleria.repository;

import com.dulceantojo.pasteleria.domain.Pedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findByUsuario_UsernameOrderByFechaDescIdPedidoDesc(String username);

    @EntityGraph(attributePaths = {"detalles", "detalles.postre"})
    Optional<Pedido> findByIdPedidoAndUsuario_Username(Integer idPedido, String username);
}