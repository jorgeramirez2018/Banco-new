package com.banconew.polizas.infrastructure.adapter.in.rest.dto;

import java.time.Instant;
import java.util.List;

/** Cuerpo de error homogeneo para todo el API. */
public record ErrorResponse(Instant instante, int estado, String codigo, String mensaje, List<String> detalles) {

    public static ErrorResponse de(int estado, String codigo, String mensaje) {
        return new ErrorResponse(Instant.now(), estado, codigo, mensaje, List.of());
    }

    public static ErrorResponse de(int estado, String codigo, String mensaje, List<String> detalles) {
        return new ErrorResponse(Instant.now(), estado, codigo, mensaje, detalles);
    }
}
