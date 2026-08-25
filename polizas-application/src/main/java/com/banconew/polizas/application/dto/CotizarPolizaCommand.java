package com.banconew.polizas.application.dto;

import com.banconew.polizas.domain.model.FormaPago;
import com.banconew.polizas.domain.model.Periodicidad;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

public record CotizarPolizaCommand(UUID clienteId,
                                   String codigoProducto,
                                   BigDecimal sumaAsegurada,
                                   FormaPago formaPago,
                                   Periodicidad periodicidad,
                                   LocalDate inicioVigencia,
                                   Map<String, String> factores) {
}
