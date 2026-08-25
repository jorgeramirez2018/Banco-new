package com.banconew.polizas.domain.service;

import com.banconew.polizas.domain.model.RamoSeguro;
import com.banconew.polizas.domain.model.vo.Dinero;

import java.math.BigDecimal;

/**
 * Patron Template Method: fija el esqueleto del calculo de la prima
 * (prima tecnica, recargo por riesgo y descuento comercial) y delega en cada
 * estrategia unicamente el factor de riesgo propio del ramo.
 */
public abstract class CalculadoraPrimaBase implements CalculadoraPrima {

    private static final BigDecimal MIL = new BigDecimal("1000");

    @Override
    public final Dinero calcular(SolicitudCotizacion solicitud) {
        Dinero primaTecnica = primaTecnica(solicitud);
        Dinero conRecargo = primaTecnica.multiplicar(factorRiesgo(solicitud));
        return conRecargo.multiplicar(solicitud.cliente().segmento().factorDescuento());
    }

    @Override
    public boolean soporta(RamoSeguro ramoConsultado) {
        return ramo() == ramoConsultado;
    }

    /** Prima tecnica: suma asegurada por la tasa por mil del producto. */
    protected Dinero primaTecnica(SolicitudCotizacion solicitud) {
        BigDecimal tasa = solicitud.producto().tasaBasePorMil().divide(MIL, 10, java.math.RoundingMode.HALF_UP);
        return solicitud.sumaAsegurada().multiplicar(tasa);
    }

    /** Multiplicador de riesgo especifico del ramo. Uno significa riesgo neutro. */
    protected abstract BigDecimal factorRiesgo(SolicitudCotizacion solicitud);
}
