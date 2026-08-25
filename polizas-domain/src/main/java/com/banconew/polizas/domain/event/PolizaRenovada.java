package com.banconew.polizas.domain.event;

import java.time.Instant;

public record PolizaRenovada(String polizaAnteriorId, String polizaNuevaId, String numeroNuevo,
                             Instant ocurridoEn) implements EventoDominio {

    @Override
    public String tipo() {
        return "poliza.renovada";
    }

    @Override
    public String agregadoId() {
        return polizaNuevaId;
    }
}
