package com.banconew.polizas.application.port.in;

import com.banconew.polizas.application.dto.DebitarPrimaCommand;
import com.banconew.polizas.application.dto.PagoResponse;

/** Puerto de entrada: cobro de la cuota de prima contra el core bancario. */
public interface DebitarPrimaUseCase {

    PagoResponse debitar(DebitarPrimaCommand comando);
}
