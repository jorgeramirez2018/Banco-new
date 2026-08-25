package com.banconew.polizas.infrastructure.adapter.out.corebancario;

import com.banconew.polizas.application.port.out.CoreBancarioPort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

/**
 * Adaptador real hacia el core bancario mediante HTTP.
 * Aplica tres patrones de resiliencia en la nube:
 * - Retry con espera exponencial para fallos transitorios.
 * - Circuit Breaker para dejar de golpear un core caido.
 * - Fallback que degrada el servicio en vez de propagar la excepcion al dominio.
 */
@Component
@ConditionalOnProperty(name = "banconew.core-bancario.modo", havingValue = "rest")
public class CoreBancarioRestAdapter implements CoreBancarioPort {

    private static final Logger LOG = LoggerFactory.getLogger(CoreBancarioRestAdapter.class);
    private static final String INSTANCIA = "coreBancario";

    private final RestClient restClient;

    public CoreBancarioRestAdapter(RestClient coreBancarioRestClient) {
        this.restClient = coreBancarioRestClient;
    }

    @Override
    @CircuitBreaker(name = INSTANCIA, fallbackMethod = "consultarCuentaFallback")
    @Retry(name = INSTANCIA)
    public CuentaBancaria consultarCuenta(String numeroCuenta) {
        return restClient.get()
                .uri("/cuentas/{numero}", numeroCuenta)
                .retrieve()
                .body(CuentaBancaria.class);
    }

    @Override
    @CircuitBreaker(name = INSTANCIA, fallbackMethod = "transaccionFallback")
    @Retry(name = INSTANCIA)
    public ResultadoTransaccion debitar(OrdenDebito orden) {
        return restClient.post()
                .uri("/transacciones/debitos")
                .header("Idempotency-Key", orden.claveIdempotencia())
                .body(orden)
                .retrieve()
                .body(ResultadoTransaccion.class);
    }

    @Override
    @CircuitBreaker(name = INSTANCIA, fallbackMethod = "transaccionAbonoFallback")
    @Retry(name = INSTANCIA)
    public ResultadoTransaccion abonar(OrdenAbono orden) {
        return restClient.post()
                .uri("/transacciones/abonos")
                .header("Idempotency-Key", orden.claveIdempotencia())
                .body(orden)
                .retrieve()
                .body(ResultadoTransaccion.class);
    }

    @SuppressWarnings("unused")
    private CuentaBancaria consultarCuentaFallback(String numeroCuenta, Throwable causa) {
        LOG.warn("Core bancario no disponible al consultar la cuenta. Se degrada la respuesta. Causa: {}",
                causa.getMessage());
        return new CuentaBancaria(numeroCuenta, "NO DISPONIBLE", false, BigDecimal.ZERO);
    }

    @SuppressWarnings("unused")
    private ResultadoTransaccion transaccionFallback(OrdenDebito orden, Throwable causa) {
        LOG.warn("Core bancario no disponible al debitar. Causa: {}", causa.getMessage());
        return ResultadoTransaccion.fallo("CORE-UNAVAILABLE",
                "El core bancario no esta disponible, el cobro se reintentara automaticamente");
    }

    @SuppressWarnings("unused")
    private ResultadoTransaccion transaccionAbonoFallback(OrdenAbono orden, Throwable causa) {
        LOG.warn("Core bancario no disponible al abonar. Causa: {}", causa.getMessage());
        return ResultadoTransaccion.fallo("CORE-UNAVAILABLE",
                "El core bancario no esta disponible, el abono quedo en cola");
    }
}
