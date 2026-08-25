package com.banconew.polizas.domain.event;

import java.time.Instant;

public record SiniestroReportado(String siniestroId, String numeroCaso, String polizaId,
                                 String montoReclamado, Instant ocurridoEn) implements EventoDominio {

    @Override
    public String tipo() {
        return "siniestro.reportado";
    }

    @Override
    public String agregadoId() {
        return siniestroId;
    }
}
