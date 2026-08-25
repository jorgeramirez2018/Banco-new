package com.banconew.polizas.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record CancelarPolizaRequest(@NotBlank String motivo) {
}
