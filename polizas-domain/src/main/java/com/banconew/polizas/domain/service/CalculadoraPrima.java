package com.banconew.polizas.domain.service;

import com.banconew.polizas.domain.model.RamoSeguro;
import com.banconew.polizas.domain.model.vo.Dinero;

/**
 * Patron Strategy: cada ramo tarifica con su propio algoritmo actuarial.
 * Anadir un ramo nuevo no obliga a modificar el codigo existente, solo a registrar una estrategia.
 */
public interface CalculadoraPrima {

    boolean soporta(RamoSeguro ramo);

    Dinero calcular(SolicitudCotizacion solicitud);

    RamoSeguro ramo();
}
