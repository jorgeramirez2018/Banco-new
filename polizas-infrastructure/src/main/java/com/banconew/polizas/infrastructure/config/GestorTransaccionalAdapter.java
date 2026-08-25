package com.banconew.polizas.infrastructure.config;

import com.banconew.polizas.application.port.out.GestorTransaccional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

/**
 * Implementa el puerto de transaccionalidad con TransactionTemplate.
 * Asi la capa de aplicacion delimita transacciones sin depender de Spring.
 */
@Component
public class GestorTransaccionalAdapter implements GestorTransaccional {

    private final TransactionTemplate transactionTemplate;

    public GestorTransaccionalAdapter(PlatformTransactionManager transactionManager) {
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    public <T> T enTransaccion(Supplier<T> operacion) {
        return transactionTemplate.execute(estado -> operacion.get());
    }
}
