package com.banconew.polizas.infrastructure.adapter.out.corebancario;

import com.banconew.polizas.application.port.out.CoreBancarioPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Adaptador de salida que simula el core bancario de BancoNew.
 * Permite ejecutar y demostrar el prototipo sin depender del sistema real.
 * Reglas de la simulacion:
 * - Las cuentas terminadas en 0000 se consideran inactivas.
 * - El saldo disponible se deriva del propio numero de cuenta para ser determinista.
 * - Las ordenes con la misma clave de idempotencia devuelven la referencia original.
 */
@Component
@ConditionalOnProperty(name = "banconew.core-bancario.modo", havingValue = "simulado", matchIfMissing = true)
public class CoreBancarioSimuladorAdapter implements CoreBancarioPort {

    private static final Logger LOG = LoggerFactory.getLogger(CoreBancarioSimuladorAdapter.class);

    private final Map<String, String> operacionesProcesadas = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(1);

    @Override
    public CuentaBancaria consultarCuenta(String numeroCuenta) {
        boolean activa = !numeroCuenta.endsWith("0000");
        BigDecimal saldo = saldoSimulado(numeroCuenta);
        LOG.debug("Consulta de cuenta {} activa={} saldo={}", enmascarar(numeroCuenta), activa, saldo);
        return new CuentaBancaria(numeroCuenta, "TITULAR SIMULADO", activa, saldo);
    }

    @Override
    public ResultadoTransaccion debitar(OrdenDebito orden) {
        String referenciaPrevia = operacionesProcesadas.get(orden.claveIdempotencia());
        if (referenciaPrevia != null) {
            return ResultadoTransaccion.exito(referenciaPrevia);
        }

        CuentaBancaria cuenta = consultarCuenta(orden.numeroCuenta());
        if (!cuenta.activa()) {
            return ResultadoTransaccion.fallo("51", "Cuenta inactiva o bloqueada");
        }
        if (cuenta.saldoDisponible().compareTo(orden.monto()) < 0) {
            return ResultadoTransaccion.fallo("116", "Fondos insuficientes");
        }

        String referencia = "DEB-" + secuencia.getAndIncrement();
        operacionesProcesadas.put(orden.claveIdempotencia(), referencia);
        LOG.info("Debito aplicado en core simulado. Referencia {} concepto {}", referencia, orden.concepto());
        return ResultadoTransaccion.exito(referencia);
    }

    @Override
    public ResultadoTransaccion abonar(OrdenAbono orden) {
        String referenciaPrevia = operacionesProcesadas.get(orden.claveIdempotencia());
        if (referenciaPrevia != null) {
            return ResultadoTransaccion.exito(referenciaPrevia);
        }
        String referencia = "ABO-" + secuencia.getAndIncrement();
        operacionesProcesadas.put(orden.claveIdempotencia(), referencia);
        LOG.info("Abono aplicado en core simulado. Referencia {} concepto {}", referencia, orden.concepto());
        return ResultadoTransaccion.exito(referencia);
    }

    private BigDecimal saldoSimulado(String numeroCuenta) {
        long ultimosDigitos = Long.parseLong(numeroCuenta.substring(Math.max(0, numeroCuenta.length() - 4)));
        return BigDecimal.valueOf(500_000L + ultimosDigitos * 1_000L);
    }

    private String enmascarar(String cuenta) {
        return cuenta.length() <= 4 ? "****" : "****" + cuenta.substring(cuenta.length() - 4);
    }
}
