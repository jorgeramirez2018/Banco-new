package com.banconew.polizas.application.port.out;

/** Puerto de salida hacia el canal de comunicaciones con el cliente. */
public interface NotificacionPort {

    void enviar(Notificacion notificacion);

    record Notificacion(String destinatario, String asunto, String cuerpo, Canal canal) {
    }

    enum Canal {
        CORREO, SMS, PUSH
    }
}
