package com.banconew.polizas.domain.service;

import com.banconew.polizas.domain.model.Cliente;
import com.banconew.polizas.domain.model.ProductoSeguro;
import com.banconew.polizas.domain.model.vo.Dinero;

import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;

/**
 * Datos de entrada para tarificar. Los factores adicionales son especificos de cada ramo
 * (por ejemplo el modelo del vehiculo o el estrato del inmueble) y por eso viajan como mapa.
 */
public record SolicitudCotizacion(ProductoSeguro producto,
                                  Cliente cliente,
                                  Dinero sumaAsegurada,
                                  LocalDate fechaCotizacion,
                                  Map<String, String> factores) {

    public SolicitudCotizacion {
        Objects.requireNonNull(producto, "El producto es obligatorio");
        Objects.requireNonNull(cliente, "El cliente es obligatorio");
        Objects.requireNonNull(sumaAsegurada, "La suma asegurada es obligatoria");
        Objects.requireNonNull(fechaCotizacion, "La fecha de cotizacion es obligatoria");
        factores = factores == null ? Map.of() : Map.copyOf(factores);
    }

    public int factorEntero(String clave, int valorPorDefecto) {
        String valor = factores.get(clave);
        if (valor == null || valor.isBlank()) {
            return valorPorDefecto;
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return valorPorDefecto;
        }
    }

    public String factorTexto(String clave, String valorPorDefecto) {
        return factores.getOrDefault(clave, valorPorDefecto);
    }
}
