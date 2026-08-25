package com.banconew.polizas.application.port.in;

import com.banconew.polizas.application.dto.PolizaResponse;

import java.util.UUID;

public interface CancelarPolizaUseCase {

    PolizaResponse cancelar(UUID polizaId, String motivo);
}
