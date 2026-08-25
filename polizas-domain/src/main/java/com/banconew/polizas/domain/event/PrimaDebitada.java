package com.banconew.polizas.domain.event;

import java.time.Instant;

public record PrimaDebitada(String polizaId, String pagoId, int numeroCuota, String monto,
                            String referencia, Instant ocurridoEn) implements EventoDominio {

    @Override
    public String tipo() {
        return "prima.debitada";
    }

    @Override
    public String agregadoId() {
        return polizaId;
    }
}
