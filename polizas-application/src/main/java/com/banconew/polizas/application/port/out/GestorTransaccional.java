package com.banconew.polizas.application.port.out;

import java.util.function.Supplier;

/**
 * Puerto de salida que delimita la transaccion sin acoplar la capa de aplicacion
 * a las anotaciones de Spring. El adaptador lo implementa con TransactionTemplate.
 */
public interface GestorTransaccional {

    <T> T enTransaccion(Supplier<T> operacion);
}
