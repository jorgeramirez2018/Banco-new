package com.banconew.polizas.infrastructure.adapter.out.event;

import com.banconew.polizas.application.port.out.PublicadorEventosPort;
import com.banconew.polizas.domain.event.EventoDominio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Publica los eventos de dominio en el contexto de Spring.
 * Migrar a Kafka o a un topico gestionado solo exige cambiar este adaptador.
 */
@Component
public class PublicadorEventosSpringAdapter implements PublicadorEventosPort {

    private static final Logger LOG = LoggerFactory.getLogger(PublicadorEventosSpringAdapter.class);

    private final ApplicationEventPublisher publicador;

    public PublicadorEventosSpringAdapter(ApplicationEventPublisher publicador) {
        this.publicador = publicador;
    }

    @Override
    public void publicar(EventoDominio evento) {
        LOG.info("Evento de dominio publicado: tipo={} agregado={} instante={}",
                evento.tipo(), evento.agregadoId(), evento.ocurridoEn());
        publicador.publishEvent(evento);
    }
}
