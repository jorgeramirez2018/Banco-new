package com.banconew.polizas.application.port.in;

import com.banconew.polizas.application.dto.DecidirSiniestroCommand;
import com.banconew.polizas.application.dto.SiniestroResponse;

import java.util.UUID;

/** Puerto de entrada: ciclo de analisis, decision y pago de la indemnizacion. */
public interface GestionarSiniestroUseCase {

    SiniestroResponse enviarAAnalisis(UUID siniestroId);

    SiniestroResponse decidir(DecidirSiniestroCommand comando);

    SiniestroResponse pagarIndemnizacion(UUID siniestroId);

    SiniestroResponse porId(UUID siniestroId);
}
