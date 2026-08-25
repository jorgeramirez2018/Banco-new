package com.banconew.polizas.domain.event;

import java.time.Instant;

public record PrimaRechazada(String polizaId, String pagoId, int numeroCuota, String motivo,
                             Instant ocurridoEn) implements EventoDominio {

    @Override
    public String tipo() {
        return "prima.rechazada";
    }

    @Override
    public String agregadoId() {
        return polizaId;
    }
}
