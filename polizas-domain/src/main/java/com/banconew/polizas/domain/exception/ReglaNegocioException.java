package com.banconew.polizas.domain.exception;

/** Se lanza cuando una operacion viola una regla de negocio del dominio. */
public class ReglaNegocioException extends DominioException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
