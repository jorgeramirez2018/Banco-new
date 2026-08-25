package com.banconew.polizas.domain.event;

import java.time.Instant;

public record PolizaEmitida(String polizaId, String numeroPoliza, String clienteId,
                            String primaAnual, Instant ocurridoEn) implements EventoDominio {

    @Override
    public String tipo() {
        return "poliza.emitida";
    }

    @Override
    public String agregadoId() {
        return polizaId;
    }
}
