package com.banconew.polizas.infrastructure.adapter.out.notificacion;

import com.banconew.polizas.application.port.out.NotificacionPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Adaptador de notificaciones del prototipo. En produccion se sustituye por
 * un adaptador contra el proveedor de correo o el bus de mensajeria,
 * sin tocar una sola linea de la capa de aplicacion.
 */
@Component
public class NotificacionLogAdapter implements NotificacionPort {

    private static final Logger LOG = LoggerFactory.getLogger(NotificacionLogAdapter.class);

    @Override
    public void enviar(Notificacion notificacion) {
        LOG.info("Notificacion [{}] para {} | {} | {}", notificacion.canal(), notificacion.destinatario(),
                notificacion.asunto(), notificacion.cuerpo());
    }
}
