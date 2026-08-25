package com.banconew.polizas.domain.exception;

/** Se lanza cuando no existe el agregado solicitado. */
public class RecursoNoEncontradoException extends DominioException {

    public RecursoNoEncontradoException(String recurso, Object identificador) {
        super(recurso + " no encontrado con identificador " + identificador);
    }
}
