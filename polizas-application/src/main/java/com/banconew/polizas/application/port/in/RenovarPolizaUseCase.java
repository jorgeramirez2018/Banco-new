package com.banconew.polizas.application.port.in;

import com.banconew.polizas.application.dto.PolizaResponse;

import java.util.UUID;

/** Puerto de entrada: emision de la poliza sucesora con la prima recalculada. */
public interface RenovarPolizaUseCase {

    PolizaResponse renovar(UUID polizaId);
}
