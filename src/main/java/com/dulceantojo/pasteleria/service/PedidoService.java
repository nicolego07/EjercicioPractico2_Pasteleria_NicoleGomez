package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.Pedido;
import java.util.List;
import java.util.Map;

public interface PedidoService {

    Integer confirmar(String username, Map<Integer, Integer> cantidades);

    List<Pedido> listarDelUsuario(String username);

    Pedido buscarDelUsuario(Integer idPedido, String username);
}