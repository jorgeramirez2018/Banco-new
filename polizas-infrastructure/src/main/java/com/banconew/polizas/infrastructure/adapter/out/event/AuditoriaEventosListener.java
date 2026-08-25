package com.banconew.polizas.infrastructure.adapter.out.event;

import com.banconew.polizas.domain.event.EventoDominio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Suscriptor de eventos de dominio. Materializa la traza de auditoria exigida
 * por el regulador sin acoplar esa responsabilidad a los casos de uso.
 */
@Component
public class AuditoriaEventosListener {

    private static final Logger AUDITORIA = LoggerFactory.getLogger("AUDITORIA");

    @EventListener
    public void registrar(EventoDominio evento) {
        AUDITORIA.info("{}|{}|{}", evento.ocurridoEn(), evento.tipo(), evento.agregadoId());
    }
}
