package com.dulceantojo.pasteleria.service.impl;

import com.dulceantojo.pasteleria.domain.DetallePedido;
import com.dulceantojo.pasteleria.domain.Pedido;
import com.dulceantojo.pasteleria.domain.Postre;
import com.dulceantojo.pasteleria.repository.PedidoRepository;
import com.dulceantojo.pasteleria.repository.PostreRepository;
import com.dulceantojo.pasteleria.repository.UsuarioRepository;
import com.dulceantojo.pasteleria.service.ParametroService;
import com.dulceantojo.pasteleria.service.PedidoService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PostreRepository postreRepository;
    private final UsuarioRepository usuarioRepository;
    private final ParametroService parametroService;

    public PedidoServiceImpl(PedidoRepository pedidoRepository,
                             PostreRepository postreRepository,
                             UsuarioRepository usuarioRepository,
                             ParametroService parametroService) {
        this.pedidoRepository = pedidoRepository;
        this.postreRepository = postreRepository;
        this.usuarioRepository = usuarioRepository;
        this.parametroService = parametroService;
    }

    @Override
    @Transactional
    public Integer confirmar(String username, Map<Integer, Integer> cantidades) {
        if (cantidades.isEmpty()) {
            throw new IllegalArgumentException("Tu carrito está vacío.");
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró tu cuenta.")));
        pedido.setFecha(LocalDateTime.now());

        BigDecimal subtotal = BigDecimal.ZERO;

        for (var item : new TreeMap<>(cantidades).entrySet()) {
            Postre postre = postreRepository.buscarParaPedido(item.getKey())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Un postre del carrito ya no existe."));

            int cantidad = item.getValue();
            if (!postre.isActivo() || cantidad < 1 || cantidad > postre.getExistencias()) {
                throw new IllegalArgumentException(
                        "Revisá la cantidad disponible de " + postre.getNombre() + ".");
            }

            DetallePedido detalle = new DetallePedido();
            detalle.setPostre(postre);
            detalle.setCantidad(cantidad);
            detalle.setPrecioHistorico(postre.getPrecio());
            pedido.agregarDetalle(detalle);

            subtotal = subtotal.add(postre.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
            postre.setExistencias(postre.getExistencias() - cantidad);
        }

        BigDecimal impuesto = subtotal.multiply(parametroService.obtenerIvaPorcentaje())
                .movePointLeft(2)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal envio = parametroService.obtenerCostoEnvio()
                .setScale(2, RoundingMode.HALF_UP);

        pedido.setSubtotal(subtotal);
        pedido.setImpuesto(impuesto);
        pedido.setEnvio(envio);
        pedido.setTotal(subtotal.add(impuesto).add(envio));

        return pedidoRepository.save(pedido).getIdPedido();
    }

    @Override
    public List<Pedido> listarDelUsuario(String username) {
        return pedidoRepository.findByUsuario_UsernameOrderByFechaDescIdPedidoDesc(username);
    }

    @Override
    public Pedido buscarDelUsuario(Integer idPedido, String username) {
        return pedidoRepository.findByIdPedidoAndUsuario_Username(idPedido, username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }
}