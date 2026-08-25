package com.banconew.polizas.application.port.in;

import com.banconew.polizas.application.dto.ClienteResponse;

import java.util.UUID;

public interface ConsultarClienteUseCase {

    ClienteResponse porId(UUID clienteId);
}
