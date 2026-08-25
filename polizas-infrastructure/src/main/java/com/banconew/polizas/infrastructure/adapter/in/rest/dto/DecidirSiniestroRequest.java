package com.banconew.polizas.infrastructure.adapter.in.rest.dto;

import com.banconew.polizas.application.dto.DecidirSiniestroCommand;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.util.UUID;

public record DecidirSiniestroRequest(boolean aprobado, BigDecimal montoAprobado, @NotBlank String sustento) {

    public DecidirSiniestroCommand aComando(UUID siniestroId) {
        return new DecidirSiniestroCommand(siniestroId, aprobado, montoAprobado, sustento);
    }
}
