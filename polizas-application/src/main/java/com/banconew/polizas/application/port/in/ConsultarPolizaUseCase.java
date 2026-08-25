package com.banconew.polizas.application.port.in;

import com.banconew.polizas.application.dto.PolizaResponse;

import java.util.List;
import java.util.UUID;

public interface ConsultarPolizaUseCase {

    PolizaResponse porId(UUID polizaId);

    PolizaResponse porNumero(String numeroPoliza);

    List<PolizaResponse> porCliente(UUID clienteId);
}
