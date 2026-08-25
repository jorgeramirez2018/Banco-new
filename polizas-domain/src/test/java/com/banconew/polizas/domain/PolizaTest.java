package com.banconew.polizas.domain;

import com.banconew.polizas.domain.exception.EstadoInvalidoException;
import com.banconew.polizas.domain.exception.ReglaNegocioException;
import com.banconew.polizas.domain.model.EstadoPoliza;
import com.banconew.polizas.domain.model.FormaPago;
import com.banconew.polizas.domain.model.Periodicidad;
import com.banconew.polizas.domain.model.Poliza;
import com.banconew.polizas.domain.model.RamoSeguro;
import com.banconew.polizas.domain.model.vo.Cobertura;
import com.banconew.polizas.domain.model.vo.Dinero;
import com.banconew.polizas.domain.model.vo.NumeroPoliza;
import com.banconew.polizas.domain.model.vo.PeriodoVigencia;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Agregado Poliza")
class PolizaTest {

    private static final LocalDate HOY = LocalDate.now();

    private Poliza polizaEnEstado(EstadoPoliza estado) {
        return new Poliza(UUID.randomUUID(), NumeroPoliza.generar(HOY.getYear(), 1), UUID.randomUUID(),
                UUID.randomUUID(), RamoSeguro.VIDA, Dinero.cop(100_000_000), Dinero.cop(1_200_000),
                List.of(new Cobertura("Fallecimiento", Dinero.cop(100_000_000), BigDecimal.ZERO)),
                new PeriodoVigencia(HOY.minusDays(10), HOY.plusMonths(11)), estado,
                FormaPago.DEBITO_AUTOMATICO, Periodicidad.MENSUAL, "1234567890", Instant.now());
    }

    @Test
    @DisplayName("pasa de COTIZADA a VIGENTE al emitirse")
    void emiteCotizacion() {
        Poliza poliza = polizaEnEstado(EstadoPoliza.COTIZADA);

        poliza.emitir(HOY);

        assertThat(poliza.estado()).isEqualTo(EstadoPoliza.VIGENTE);
        assertThat(poliza.estaVigente()).isTrue();
    }

    @Test
    @DisplayName("no permite emitir dos veces la misma poliza")
    void noEmiteDosVeces() {
        Poliza poliza = polizaEnEstado(EstadoPoliza.VIGENTE);

        assertThatThrownBy(() -> poliza.emitir(HOY))
                .isInstanceOf(EstadoInvalidoException.class)
                .hasMessageContaining("COTIZADA");
    }

    @Test
    @DisplayName("suspende por mora y rehabilita tras el pago")
    void suspendeYRehabilita() {
        Poliza poliza = polizaEnEstado(EstadoPoliza.VIGENTE);

        poliza.suspenderPorMora();
        assertThat(poliza.estado()).isEqualTo(EstadoPoliza.SUSPENDIDA);

        poliza.rehabilitar();
        assertThat(poliza.estado()).isEqualTo(EstadoPoliza.VIGENTE);
    }

    @Test
    @DisplayName("niega cobertura cuando la poliza no esta vigente")
    void niegaCoberturaSinVigencia() {
        Poliza poliza = polizaEnEstado(EstadoPoliza.SUSPENDIDA);

        assertThatThrownBy(() -> poliza.validarCoberturaEn(HOY))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("no otorga cobertura");
    }

    @Test
    @DisplayName("niega cobertura para hechos fuera de la vigencia")
    void niegaCoberturaFueraDeVigencia() {
        Poliza poliza = polizaEnEstado(EstadoPoliza.VIGENTE);

        assertThatThrownBy(() -> poliza.validarCoberturaEn(HOY.minusMonths(6)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("fuera de la vigencia");
    }

    @Test
    @DisplayName("rechaza reclamaciones por encima de la suma asegurada")
    void rechazaReclamacionExcesiva() {
        Poliza poliza = polizaEnEstado(EstadoPoliza.VIGENTE);

        assertThatThrownBy(() -> poliza.validarMontoReclamado(Dinero.cop(150_000_000)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("supera la suma asegurada");
    }

    @Test
    @DisplayName("calcula el valor de la cuota segun la periodicidad")
    void calculaValorCuota() {
        Poliza poliza = polizaEnEstado(EstadoPoliza.VIGENTE);

        assertThat(poliza.valorCuota().valor()).isEqualByComparingTo("100000.00");
    }

    @Test
    @DisplayName("genera la poliza sucesora y marca la anterior como renovada")
    void renuevaPoliza() {
        Poliza poliza = polizaEnEstado(EstadoPoliza.VIGENTE);
        NumeroPoliza numeroNuevo = NumeroPoliza.generar(HOY.getYear() + 1, 2);

        Poliza sucesora = poliza.renovar(numeroNuevo, Dinero.cop(1_300_000), 12, HOY.plusMonths(11));

        assertThat(poliza.estado()).isEqualTo(EstadoPoliza.RENOVADA);
        assertThat(sucesora.estado()).isEqualTo(EstadoPoliza.COTIZADA);
        assertThat(sucesora.vigencia().inicio()).isEqualTo(poliza.vigencia().fin());
    }

    @Test
    @DisplayName("exige motivo al cancelar")
    void exigeMotivoAlCancelar() {
        Poliza poliza = polizaEnEstado(EstadoPoliza.VIGENTE);

        assertThatThrownBy(() -> poliza.cancelar("  "))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("motivo");
    }
}
