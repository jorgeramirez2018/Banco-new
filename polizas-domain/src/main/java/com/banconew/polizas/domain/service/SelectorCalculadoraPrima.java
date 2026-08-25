package com.banconew.polizas.domain.service;

import com.banconew.polizas.domain.exception.ReglaNegocioException;
import com.banconew.polizas.domain.model.RamoSeguro;
import com.banconew.polizas.domain.model.vo.Dinero;

import java.util.List;
import java.util.Objects;

/**
 * Contexto del patron Strategy. Resuelve en tiempo de ejecucion que calculadora
 * corresponde al ramo del producto cotizado.
 */
public class SelectorCalculadoraPrima {

    private final List<CalculadoraPrima> calculadoras;

    public SelectorCalculadoraPrima(List<CalculadoraPrima> calculadoras) {
        this.calculadoras = List.copyOf(Objects.requireNonNull(calculadoras, "Las calculadoras son obligatorias"));
        if (this.calculadoras.isEmpty()) {
            throw new IllegalArgumentException("Debe registrarse al menos una calculadora de prima");
        }
    }

    public CalculadoraPrima para(RamoSeguro ramo) {
        return calculadoras.stream()
                .filter(calculadora -> calculadora.soporta(ramo))
                .findFirst()
                .orElseThrow(() -> new ReglaNegocioException("No existe tarifario configurado para el ramo " + ramo));
    }

    public Dinero cotizar(SolicitudCotizacion solicitud) {
        return para(solicitud.producto().ramo()).calcular(solicitud);
    }
}
