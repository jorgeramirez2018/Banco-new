package com.banconew.polizas.infrastructure.adapter.in.rest.dto;

import com.banconew.polizas.application.dto.CotizarPolizaCommand;
import com.banconew.polizas.domain.model.FormaPago;
import com.banconew.polizas.domain.model.Periodicidad;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

public record CotizarPolizaRequest(
        @NotNull UUID clienteId,
        @NotBlank String codigoProducto,
        @NotNull @DecimalMin(value = "1.0", message = "La suma asegurada debe ser positiva") BigDecimal sumaAsegurada,
        @NotNull FormaPago formaPago,
        @NotNull Periodicidad periodicidad,
        LocalDate inicioVigencia,
        Map<String, String> factores) {

    public CotizarPolizaCommand aComando() {
        return new CotizarPolizaCommand(clienteId, codigoProducto, sumaAsegurada, formaPago,
                periodicidad, inicioVigencia, factores == null ? Map.of() : factores);
    }
}
