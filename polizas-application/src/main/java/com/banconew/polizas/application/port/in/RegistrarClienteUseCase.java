package com.banconew.polizas.application.port.in;

import com.banconew.polizas.application.dto.ClienteResponse;
import com.banconew.polizas.application.dto.RegistrarClienteCommand;

/** Puerto de entrada: alta del tomador en el sistema de polizas. */
public interface RegistrarClienteUseCase {

    ClienteResponse registrar(RegistrarClienteCommand comando);
}
