package com.banconew.polizas.application.port.in;

import com.banconew.polizas.application.dto.CotizarPolizaCommand;
import com.banconew.polizas.application.dto.PolizaResponse;

/** Puerto de entrada: tarificacion y creacion de la poliza en estado COTIZADA. */
public interface CotizarPolizaUseCase {

    PolizaResponse cotizar(CotizarPolizaCommand comando);
}
