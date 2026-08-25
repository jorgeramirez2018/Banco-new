package com.banconew.polizas.application.port.in;

import com.banconew.polizas.application.dto.PagoResponse;

import java.util.List;
import java.util.UUID;

public interface ConsultarPagosUseCase {

    List<PagoResponse> porPoliza(UUID polizaId);
}
