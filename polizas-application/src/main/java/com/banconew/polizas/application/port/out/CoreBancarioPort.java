package com.banconew.polizas.application.port.out;

import java.math.BigDecimal;

/**
 * Puerto de salida hacia el core bancario de BancoNew.
 * El adaptador que lo implementa aplica Circuit Breaker, Retry y Timeout,
 * de modo que la indisponibilidad del core nunca se propaga al nucleo de negocio.
 */
public interface CoreBancarioPort {

    CuentaBancaria consultarCuenta(String numeroCuenta);

    ResultadoTransaccion debitar(OrdenDebito orden);

    ResultadoTransaccion abonar(OrdenAbono orden);

    record CuentaBancaria(String numeroCuenta, String titular, boolean activa, BigDecimal saldoDisponible) {
    }

    record OrdenDebito(String numeroCuenta, BigDecimal monto, String moneda,
                       String concepto, String claveIdempotencia) {
    }

    record OrdenAbono(String numeroCuenta, BigDecimal monto, String moneda,
                      String concepto, String claveIdempotencia) {
    }

    record ResultadoTransaccion(boolean exitosa, String referencia, String codigoRespuesta, String mensaje) {

        public static ResultadoTransaccion exito(String referencia) {
            return new ResultadoTransaccion(true, referencia, "00", "Transaccion aprobada");
        }

        public static ResultadoTransaccion fallo(String codigo, String mensaje) {
            return new ResultadoTransaccion(false, null, codigo, mensaje);
        }
    }
}
