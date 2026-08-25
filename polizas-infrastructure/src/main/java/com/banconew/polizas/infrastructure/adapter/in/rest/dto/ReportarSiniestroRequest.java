package com.banconew.polizas.infrastructure.adapter.in.rest.dto;

import com.banconew.polizas.application.dto.ReportarSiniestroCommand;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ReportarSiniestroRequest(
        @NotNull UUID polizaId,
        @NotNull @PastOrPresent LocalDate fechaOcurrencia,
        @NotBlank String descripcion,
        @NotNull @DecimalMin(value = "1.0") BigDecimal montoReclamado) {

    public ReportarSiniestroCommand aComando() {
        return new ReportarSiniestroCommand(polizaId, fechaOcurrencia, descripcion, montoReclamado);
    }
}
