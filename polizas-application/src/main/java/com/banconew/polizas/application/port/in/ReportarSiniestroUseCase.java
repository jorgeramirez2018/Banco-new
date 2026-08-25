package com.banconew.polizas.application.port.in;

import com.banconew.polizas.application.dto.ReportarSiniestroCommand;
import com.banconew.polizas.application.dto.SiniestroResponse;

/** Puerto de entrada: aviso de siniestro por parte del asegurado. */
public interface ReportarSiniestroUseCase {

    SiniestroResponse reportar(ReportarSiniestroCommand comando);
}
