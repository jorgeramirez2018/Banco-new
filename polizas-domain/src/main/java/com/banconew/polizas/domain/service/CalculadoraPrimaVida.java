package com.banconew.polizas.domain.service;

import com.banconew.polizas.domain.model.RamoSeguro;

import java.math.BigDecimal;

/** Tarificacion de vida: el recargo crece con la edad del asegurado y con el habito de fumar. */
public class CalculadoraPrimaVida extends CalculadoraPrimaBase {

    private static final BigDecimal RECARGO_FUMADOR = new BigDecimal("1.35");

    @Override
    public RamoSeguro ramo() {
        return RamoSeguro.VIDA;
    }

    @Override
    protected BigDecimal factorRiesgo(SolicitudCotizacion solicitud) {
        int edad = solicitud.cliente().edadA(solicitud.fechaCotizacion());
        BigDecimal factorEdad;
        if (edad < 30) {
            factorEdad = new BigDecimal("0.90");
        } else if (edad < 45) {
            factorEdad = new BigDecimal("1.00");
        } else if (edad < 60) {
            factorEdad = new BigDecimal("1.40");
        } else {
            factorEdad = new BigDecimal("2.10");
        }
        boolean fumador = Boolean.parseBoolean(solicitud.factorTexto("fumador", "false"));
        return fumador ? factorEdad.multiply(RECARGO_FUMADOR) : factorEdad;
    }
}
