package com.dulceantojo.pasteleria.service.impl;

import com.dulceantojo.pasteleria.domain.Postre;
import com.dulceantojo.pasteleria.repository.PostreRepository;
import com.dulceantojo.pasteleria.service.CarritoService;
import com.dulceantojo.pasteleria.service.ParametroService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;
import com.dulceantojo.pasteleria.service.PedidoService;

@Service
@SessionScope
public class CarritoServiceImpl implements CarritoService {

    private final PostreRepository postreRepository;
    private final ParametroService parametroService;
    private final Map<Integer, Integer> cantidades = new LinkedHashMap<>();
    private final PedidoService pedidoService;

public CarritoServiceImpl(PostreRepository postreRepository,
                         ParametroService parametroService,
                         PedidoService pedidoService) {
    this.postreRepository = postreRepository;
    this.parametroService = parametroService;
    this.pedidoService = pedidoService;
}

    @Override
    public synchronized void agregar(Integer idPostre) {
        cambiarCantidad(idPostre, cantidades.getOrDefault(idPostre, 0) + 1);
    }

    @Override
    public synchronized void cambiarCantidad(Integer idPostre, int cantidad) {
        Postre postre = postreRepository.findById(idPostre)
                .orElseThrow(() -> new IllegalArgumentException("El postre ya no existe."));

        if (!postre.isActivo()) {
            throw new IllegalArgumentException("El postre no está disponible.");
        }

        if (cantidad < 1 || cantidad > postre.getExistencias()) {
            throw new IllegalArgumentException(
                    "Cantidad inválida. Existencias disponibles: " + postre.getExistencias());
        }

        cantidades.put(idPostre, cantidad);
    }

    @Override
    public synchronized void eliminar(Integer idPostre) {
        cantidades.remove(idPostre);
    }

    @Override
    public synchronized Resumen resumen() {
        List<Linea> lineas = postreRepository.findAllById(cantidades.keySet()).stream()
                .map(postre -> {
                    Integer id = postre.getIdPostre();
                    int cantidad = cantidades.get(id);
                    BigDecimal precio = postre.getPrecio();
                    return new Linea(id, postre.getNombre(), precio, cantidad,
                            precio.multiply(BigDecimal.valueOf(cantidad)));
                })
                .toList();

        BigDecimal subtotal = lineas.stream()
                .map(Linea::importe)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal impuesto = BigDecimal.ZERO;
        BigDecimal envio = BigDecimal.ZERO;

        if (!lineas.isEmpty()) {
            impuesto = subtotal.multiply(parametroService.obtenerIvaPorcentaje())
                    .movePointLeft(2)
                    .setScale(2, RoundingMode.HALF_UP);
            envio = parametroService.obtenerCostoEnvio()
                    .setScale(2, RoundingMode.HALF_UP);
        }

        return new Resumen(lineas, subtotal, impuesto, envio,
                subtotal.add(impuesto).add(envio));
    }
    @Override
public synchronized Integer confirmar(String username) {
    Integer idPedido = pedidoService.confirmar(username, Map.copyOf(cantidades));
    cantidades.clear();
    return idPedido;
}
}