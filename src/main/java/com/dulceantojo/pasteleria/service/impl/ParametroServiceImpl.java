package com.dulceantojo.pasteleria.service.impl;

import com.dulceantojo.pasteleria.domain.Parametro;
import com.dulceantojo.pasteleria.repository.ParametroRepository;
import com.dulceantojo.pasteleria.service.ParametroService;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ParametroServiceImpl implements ParametroService {

    private final ParametroRepository parametroRepository;

    public ParametroServiceImpl(ParametroRepository parametroRepository) {
        this.parametroRepository = parametroRepository;
    }

    @Override
    public BigDecimal obtenerIvaPorcentaje() {
        return obtenerValorNumerico("IVA_PORCENTAJE");
    }

    @Override
    public BigDecimal obtenerCostoEnvio() {
        return obtenerValorNumerico("COSTO_ENVIO");
    }

    private BigDecimal obtenerValorNumerico(String clave) {
        String valor = parametroRepository.findByClave(clave)
                .map(Parametro::getValor)
                .orElseThrow(() -> new IllegalStateException("Falta el parámetro " + clave));

        try {
            return new BigDecimal(valor.trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("El parámetro " + clave + " debe ser numérico", e);
        }
    }
    @Override
public List<Parametro> listar() {
    return parametroRepository.findAll(Sort.by("clave"));
}

@Override
public Parametro buscar(Integer id) {
    return parametroRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Parámetro no encontrado"));
}

@Override
@Transactional
public void guardar(Integer id, String clave, String valor, String descripcion) {
    clave = clave.trim().toUpperCase(Locale.ROOT);
    valor = valor.trim();
    descripcion = descripcion.trim();

    if (clave.isEmpty() || clave.length() > 40 || valor.isEmpty()
            || valor.length() > 60 || descripcion.length() > 120) {
        throw new IllegalArgumentException("Revisá la clave, el valor y la descripción.");
    }

    Parametro parametro = id == null ? new Parametro() : buscar(id);
    String claveAnterior = parametro.getClave();

    if (esDelCarrito(claveAnterior) && !clave.equals(claveAnterior)) {
        throw new IllegalArgumentException("La clave de IVA o envío debe conservarse.");
    }

    if (esDelCarrito(clave)) {
        validarValorDelCarrito(clave, valor);
    }

    parametro.setClave(clave);
    parametro.setValor(valor);
    parametro.setDescripcion(descripcion);
    parametroRepository.save(parametro);
}

@Override
@Transactional
public void eliminar(Integer id) {
    Parametro parametro = buscar(id);
    if (esDelCarrito(parametro.getClave())) {
        throw new IllegalArgumentException("El carrito necesita este parámetro para calcular el total.");
    }
    parametroRepository.delete(parametro);
}

private boolean esDelCarrito(String clave) {
    return "IVA_PORCENTAJE".equals(clave) || "COSTO_ENVIO".equals(clave);
}

private void validarValorDelCarrito(String clave, String valor) {
    if (!valor.matches("\\d{1,10}(\\.\\d{1,2})?")) {
        throw new IllegalArgumentException(
                "Ingresá un número positivo o cero, con punto y hasta dos decimales.");
    }

    if ("IVA_PORCENTAJE".equals(clave)
            && new BigDecimal(valor).compareTo(BigDecimal.valueOf(100)) > 0) {
        throw new IllegalArgumentException("El IVA debe estar entre 0 y 100.");
    }
}
}