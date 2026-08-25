package com.banconew.polizas.domain.event;

import java.time.Instant;

/**
 * Contrato comun de los eventos de dominio. Permite desacoplar los efectos secundarios
 * (notificaciones, auditoria, analitica) de la logica de negocio que los origina.
 */
public interface EventoDominio {

    String tipo();

    Instant ocurridoEn();

    String agregadoId();
}
