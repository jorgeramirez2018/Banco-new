package com.banconew.polizas.application;

import com.banconew.polizas.application.dto.DebitarPrimaCommand;
import com.banconew.polizas.application.dto.PagoResponse;
import com.banconew.polizas.application.port.out.ClienteRepositoryPort;
import com.banconew.polizas.application.port.out.CoreBancarioPort;
import com.banconew.polizas.application.port.out.GestorTransaccional;
import com.banconew.polizas.application.port.out.NotificacionPort;
import com.banconew.polizas.application.port.out.PagoPrimaRepositoryPort;
import com.banconew.polizas.application.port.out.PolizaRepositoryPort;
import com.banconew.polizas.application.port.out.PublicadorEventosPort;
import com.banconew.polizas.application.service.PagoPrimaService;
import com.banconew.polizas.domain.model.EstadoPago;
import com.banconew.polizas.domain.model.EstadoPoliza;
import com.banconew.polizas.domain.model.FormaPago;
import com.banconew.polizas.domain.model.PagoPrima;
import com.banconew.polizas.domain.model.Periodicidad;
import com.banconew.polizas.domain.model.Poliza;
import com.banconew.polizas.domain.model.RamoSeguro;
import com.banconew.polizas.domain.model.vo.Cobertura;
import com.banconew.polizas.domain.model.vo.Dinero;
import com.banconew.polizas.domain.model.vo.NumeroPoliza;
import com.banconew.polizas.domain.model.vo.PeriodoVigencia;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Caso de uso de debito de prima")
class PagoPrimaServiceTest {

    @Mock private PagoPrimaRepositoryPort pagoRepository;
    @Mock private PolizaRepositoryPort polizaRepository;
    @Mock private ClienteRepositoryPort clienteRepository;
    @Mock private CoreBancarioPort coreBancario;
    @Mock private NotificacionPort notificaciones;
    @Mock private PublicadorEventosPort publicador;
    @Mock private GestorTransaccional transacciones;

    private PagoPrimaService servicio;
    private Poliza poliza;

    @BeforeEach
    void prepararEscenario() {
        when(transacciones.enTransaccion(any())).thenAnswer(invocacion -> {
            Supplier<?> operacion = invocacion.getArgument(0);
            return operacion.get();
        });
        when(pagoRepository.guardar(any(PagoPrima.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        poliza = new Poliza(UUID.randomUUID(), NumeroPoliza.generar(LocalDate.now().getYear(), 1),
                UUID.randomUUID(), UUID.randomUUID(), RamoSeguro.VIDA, Dinero.cop(100_000_000),
                Dinero.cop(1_200_000),
                List.of(new Cobertura("Fallecimiento", Dinero.cop(100_000_000), BigDecimal.ZERO)),
                new PeriodoVigencia(LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(10)),
                EstadoPoliza.VIGENTE, FormaPago.DEBITO_AUTOMATICO, Periodicidad.MENSUAL,
                "1234567890", Instant.now());

        servicio = new PagoPrimaService(pagoRepository, polizaRepository, clienteRepository,
                coreBancario, notificaciones, publicador, transacciones);
    }

    @Test
    @DisplayName("no vuelve a debitar cuando la clave de idempotencia ya fue procesada")
    void respetaIdempotencia() {
        PagoPrima yaAplicado = PagoPrima.programar(poliza.id(), 1, Dinero.cop(100_000), LocalDate.now());
        yaAplicado.aplicar("DEB-1", LocalDate.now(), "clave-123");
        when(pagoRepository.buscarPorClaveIdempotencia("clave-123")).thenReturn(Optional.of(yaAplicado));

        PagoResponse respuesta = servicio.debitar(new DebitarPrimaCommand(poliza.id(), 1, "clave-123"));

        assertThat(respuesta.estado()).isEqualTo(EstadoPago.APLICADO);
        assertThat(respuesta.referenciaDebito()).isEqualTo("DEB-1");
        verify(coreBancario, never()).debitar(any());
    }

    @Test
    @DisplayName("aplica la cuota cuando el core bancario aprueba el debito")
    void aplicaCuotaAprobada() {
        PagoPrima cuota = PagoPrima.programar(poliza.id(), 1, Dinero.cop(100_000), LocalDate.now());
        when(pagoRepository.buscarPorClaveIdempotencia("clave-ok")).thenReturn(Optional.empty());
        when(polizaRepository.buscarPorId(poliza.id())).thenReturn(Optional.of(poliza));
        when(pagoRepository.buscarPorPolizaYCuota(poliza.id(), 1)).thenReturn(Optional.of(cuota));
        when(coreBancario.debitar(any())).thenReturn(CoreBancarioPort.ResultadoTransaccion.exito("DEB-99"));

        PagoResponse respuesta = servicio.debitar(new DebitarPrimaCommand(poliza.id(), 1, "clave-ok"));

        assertThat(respuesta.estado()).isEqualTo(EstadoPago.APLICADO);
        assertThat(respuesta.referenciaDebito()).isEqualTo("DEB-99");
        verify(publicador).publicar(any());
    }

    @Test
    @DisplayName("suspende la poliza cuando el debito falla y la cuota esta en mora")
    void suspendePolizaPorMora() {
        PagoPrima cuotaVencida = PagoPrima.programar(poliza.id(), 1, Dinero.cop(100_000),
                LocalDate.now().minusDays(10));
        when(pagoRepository.buscarPorClaveIdempotencia("clave-mora")).thenReturn(Optional.empty());
        when(polizaRepository.buscarPorId(poliza.id())).thenReturn(Optional.of(poliza));
        when(pagoRepository.buscarPorPolizaYCuota(poliza.id(), 1)).thenReturn(Optional.of(cuotaVencida));
        when(coreBancario.debitar(any()))
                .thenReturn(CoreBancarioPort.ResultadoTransaccion.fallo("116", "Fondos insuficientes"));
        when(clienteRepository.buscarPorId(any())).thenReturn(Optional.empty());

        PagoResponse respuesta = servicio.debitar(new DebitarPrimaCommand(poliza.id(), 1, "clave-mora"));

        assertThat(respuesta.estado()).isEqualTo(EstadoPago.RECHAZADO);
        assertThat(poliza.estado()).isEqualTo(EstadoPoliza.SUSPENDIDA);
        verify(polizaRepository).guardar(poliza);
    }
}
