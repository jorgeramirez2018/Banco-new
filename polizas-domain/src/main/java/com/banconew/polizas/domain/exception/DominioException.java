package com.banconew.polizas.domain.exception;

/** Excepcion base para las violaciones de reglas de negocio del dominio. */
public abstract class DominioException extends RuntimeException {

    protected DominioException(String mensaje) {
        super(mensaje);
    }
}
