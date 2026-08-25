package com.banconew.polizas.domain.event;

import java.time.Instant;

public record SiniestroResuelto(String siniestroId, String numeroCaso, String polizaId,
                                String decision, String montoAprobado,
                                Instant ocurridoEn) implements EventoDominio {

    @Override
    public String tipo() {
        return "siniestro.resuelto";
    }

    @Override
    public String agregadoId() {
        return siniestroId;
    }
}
