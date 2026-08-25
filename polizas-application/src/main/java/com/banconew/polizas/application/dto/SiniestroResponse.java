package com.banconew.polizas.application.dto;

import com.banconew.polizas.domain.model.EstadoSiniestro;
import com.banconew.polizas.domain.model.Siniestro;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record SiniestroResponse(UUID id,
                                String numeroCaso,
                                UUID polizaId,
                                LocalDate fechaOcurrencia,
                                LocalDate fechaReporte,
                                String descripcion,
                                BigDecimal montoReclamado,
                                BigDecimal montoAprobado,
                                EstadoSiniestro estado,
                                String motivoDecision) {

    public static SiniestroResponse desde(Siniestro siniestro) {
        return new SiniestroResponse(siniestro.id(), siniestro.numeroCaso(), siniestro.polizaId(),
                siniestro.fechaOcurrencia(), siniestro.fechaReporte(), siniestro.descripcion(),
                siniestro.montoReclamado().valor(),
                siniestro.montoAprobado() == null ? null : siniestro.montoAprobado().valor(),
                siniestro.estado(), siniestro.motivoDecision());
    }
}
