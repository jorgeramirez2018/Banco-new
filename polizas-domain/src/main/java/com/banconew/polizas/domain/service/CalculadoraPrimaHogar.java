package com.banconew.polizas.domain.service;

import com.banconew.polizas.domain.model.RamoSeguro;

import java.math.BigDecimal;

/** Tarificacion de hogar: zona sismica y antiguedad de la construccion. */
public class CalculadoraPrimaHogar extends CalculadoraPrimaBase {

    @Override
    public RamoSeguro ramo() {
        return RamoSeguro.HOGAR;
    }

    @Override
    protected BigDecimal factorRiesgo(SolicitudCotizacion solicitud) {
        BigDecimal factor = new BigDecimal("1.00");

        String zona = solicitud.factorTexto("zonaSismica", "BAJA").toUpperCase();
        if ("ALTA".equals(zona)) {
            factor = factor.multiply(new BigDecimal("1.50"));
        } else if ("MEDIA".equals(zona)) {
            factor = factor.multiply(new BigDecimal("1.20"));
        }

        int antiguedadInmueble = solicitud.factorEntero("antiguedadInmueble", 0);
        if (antiguedadInmueble > 30) {
            factor = factor.multiply(new BigDecimal("1.30"));
        } else if (antiguedadInmueble > 15) {
            factor = factor.multiply(new BigDecimal("1.15"));
        }
        return factor;
    }
}
