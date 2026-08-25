package com.banconew.polizas.application.port.in;

import com.banconew.polizas.application.dto.PolizaResponse;

import java.util.UUID;

/** Puerto de entrada: formalizacion del contrato y generacion del plan de cuotas. */
public interface EmitirPolizaUseCase {

    PolizaResponse emitir(UUID polizaId);
}
