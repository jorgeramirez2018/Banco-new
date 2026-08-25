package com.banconew.polizas.domain.service;

import com.banconew.polizas.domain.model.RamoSeguro;

import java.math.BigDecimal;

/** Tarificacion de automoviles: antiguedad del vehiculo, uso declarado y edad del conductor. */
public class CalculadoraPrimaAutomovil extends CalculadoraPrimaBase {

    @Override
    public RamoSeguro ramo() {
        return RamoSeguro.AUTOMOVIL;
    }

    @Override
    protected BigDecimal factorRiesgo(SolicitudCotizacion solicitud) {
        int anioVehiculo = solicitud.factorEntero("anioVehiculo", solicitud.fechaCotizacion().getYear());
        int antiguedad = Math.max(0, solicitud.fechaCotizacion().getYear() - anioVehiculo);

        BigDecimal factor = new BigDecimal("1.00");
        if (antiguedad > 10) {
            factor = factor.multiply(new BigDecimal("1.45"));
        } else if (antiguedad > 5) {
            factor = factor.multiply(new BigDecimal("1.20"));
        }

        String uso = solicitud.factorTexto("uso", "PARTICULAR").toUpperCase();
        if ("PUBLICO".equals(uso)) {
            factor = factor.multiply(new BigDecimal("1.60"));
        } else if ("COMERCIAL".equals(uso)) {
            factor = factor.multiply(new BigDecimal("1.30"));
        }

        if (solicitud.cliente().edadA(solicitud.fechaCotizacion()) < 25) {
            factor = factor.multiply(new BigDecimal("1.25"));
        }
        return factor;
    }
}
