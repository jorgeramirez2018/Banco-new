package com.banconew.polizas.application.dto;

import com.banconew.polizas.domain.model.vo.Cobertura;

import java.math.BigDecimal;

public record CoberturaResponse(String nombre, BigDecimal limiteAsegurado, BigDecimal deduciblePorcentaje) {

    public static CoberturaResponse desde(Cobertura cobertura) {
        return new CoberturaResponse(cobertura.nombre(), cobertura.limiteAsegurado().valor(),
                cobertura.deduciblePorcentaje());
    }
}
