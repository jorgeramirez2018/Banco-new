package com.banconew.polizas.domain.exception;

/** Se lanza cuando se intenta una transicion de estado no permitida. */
public class EstadoInvalidoException extends DominioException {

    public EstadoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
