package com.banconew.polizas.domain.event;

import java.time.Instant;

public record PolizaCancelada(String polizaId, String numeroPoliza, String motivo,
                              Instant ocurridoEn) implements EventoDominio {

    @Override
    public String tipo() {
        return "poliza.cancelada";
    }

    @Override
    public String agregadoId() {
        return polizaId;
    }
}
