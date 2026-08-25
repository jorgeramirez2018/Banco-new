package com.banconew.polizas.domain.service;

import com.banconew.polizas.domain.model.RamoSeguro;

import java.math.BigDecimal;

/** Tarificacion de desempleo: tipo de contrato y antiguedad laboral del tomador. */
public class CalculadoraPrimaDesempleo extends CalculadoraPrimaBase {

    @Override
    public RamoSeguro ramo() {
        return RamoSeguro.DESEMPLEO;
    }

    @Override
    protected BigDecimal factorRiesgo(SolicitudCotizacion solicitud) {
        String contrato = solicitud.factorTexto("tipoContrato", "INDEFINIDO").toUpperCase();
        BigDecimal factor = switch (contrato) {
            case "INDEFINIDO" -> new BigDecimal("1.00");
            case "FIJO" -> new BigDecimal("1.25");
            case "PRESTACION_SERVICIOS" -> new BigDecimal("1.60");
            default -> new BigDecimal("1.40");
        };
        int mesesAntiguedad = solicitud.factorEntero("mesesAntiguedadLaboral", 12);
        if (mesesAntiguedad < 6) {
            factor = factor.multiply(new BigDecimal("1.30"));
        }
        return factor;
    }
}
