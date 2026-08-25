package com.banconew.polizas.domain.model.vo;

import java.math.BigDecimal;
import java.util.Objects;

/** Amparo concreto incluido en una poliza, con su limite y su deducible. */
public record Cobertura(String nombre, Dinero limiteAsegurado, BigDecimal deduciblePorcentaje) {

    public Cobertura {
        Objects.requireNonNull(nombre, "El nombre de la cobertura es obligatorio");
        Objects.requireNonNull(limiteAsegurado, "El limite asegurado es obligatorio");
        Objects.requireNonNull(deduciblePorcentaje, "El deducible es obligatorio");
        if (nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la cobertura no puede estar vacio");
        }
        if (deduciblePorcentaje.signum() < 0 || deduciblePorcentaje.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("El deducible debe estar entre 0 y 1: " + deduciblePorcentaje);
        }
    }

    public Dinero deducibleSobre(Dinero monto) {
        return monto.multiplicar(deduciblePorcentaje);
    }
}
