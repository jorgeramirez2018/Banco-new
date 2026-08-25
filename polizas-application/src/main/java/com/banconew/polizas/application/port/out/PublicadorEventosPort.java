package com.banconew.polizas.application.port.out;

import com.banconew.polizas.domain.event.EventoDominio;

/** Puerto de salida para publicar eventos de dominio hacia el bus de integracion. */
public interface PublicadorEventosPort {

    void publicar(EventoDominio evento);
}
