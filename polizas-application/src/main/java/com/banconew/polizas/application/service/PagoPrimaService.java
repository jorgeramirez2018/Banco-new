package com.banconew.polizas.application.service;

import com.banconew.polizas.application.dto.DebitarPrimaCommand;
import com.banconew.polizas.application.dto.PagoResponse;
import com.banconew.polizas.application.port.in.ConsultarPagosUseCase;
import com.banconew.polizas.application.port.in.DebitarPrimaUseCase;
import com.banconew.polizas.application.port.out.ClienteRepositoryPort;
import com.banconew.polizas.application.port.out.CoreBancarioPort;
import com.banconew.polizas.application.port.out.GestorTransaccional;
import com.banconew.polizas.application.port.out.NotificacionPort;
import com.banconew.polizas.application.port.out.PagoPrimaRepositoryPort;
import com.banconew.polizas.application.port.out.PolizaRepositoryPort;
import com.banconew.polizas.application.port.out.PublicadorEventosPort;
import com.banconew.polizas.domain.event.PrimaDebitada;
import com.banconew.polizas.domain.event.PrimaRechazada;
import com.banconew.polizas.domain.exception.RecursoNoEncontradoException;
import com.banconew.polizas.domain.exception.ReglaNegocioException;
import com.banconew.polizas.domain.model.EstadoPago;
import com.banconew.polizas.domain.model.EstadoPoliza;
import com.banconew.polizas.domain.model.PagoPrima;
import com.banconew.polizas.domain.model.Poliza;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Caso de uso de cobro de la prima contra el core bancario.
 * Implementa idempotencia: si la misma clave llega dos veces se devuelve el resultado original
 * en lugar de generar un segundo debito sobre la cuenta del cliente.
 */
public class PagoPrimaService implements DebitarPrimaUseCase, ConsultarPagosUseCase {

    private final PagoPrimaRepositoryPort pagoRepository;
    private final PolizaRepositoryPort polizaRepository;
    private final ClienteRepositoryPort clienteRepository;
    private final CoreBancarioPort coreBancario;
    private final NotificacionPort notificaciones;
    private final PublicadorEventosPort publicador;
    private final GestorTransaccional transacciones;

    public PagoPrimaService(PagoPrimaRepositoryPort pagoRepository,
                            PolizaRepositoryPort polizaRepository,
                            ClienteRepositoryPort clienteRepository,
                            CoreBancarioPort coreBancario,
                            NotificacionPort notificaciones,
                            PublicadorEventosPort publicador,
                            GestorTransaccional transacciones) {
        this.pagoRepository = pagoRepository;
        this.polizaRepository = polizaRepository;
        this.clienteRepository = clienteRepository;
        this.coreBancario = coreBancario;
        this.notificaciones = notificaciones;
        this.publicador = publicador;
        this.transacciones = transacciones;
    }

    @Override
    public PagoResponse debitar(DebitarPrimaCommand comando) {
        Optional<PagoPrima> yaProcesado = pagoRepository.buscarPorClaveIdempotencia(comando.claveIdempotencia());
        if (yaProcesado.isPresent()) {
            return PagoResponse.desde(yaProcesado.get());
        }

        return transacciones.enTransaccion(() -> {
            Poliza poliza = polizaRepository.buscarPorId(comando.polizaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Poliza", comando.polizaId()));
            PagoPrima cuota = resolverCuota(comando, poliza);

            if (cuota.estado() == EstadoPago.APLICADO) {
                return PagoResponse.desde(cuota);
            }

            CoreBancarioPort.ResultadoTransaccion resultado = coreBancario.debitar(
                    new CoreBancarioPort.OrdenDebito(poliza.cuentaDebito(), cuota.monto().valor(),
                            cuota.monto().moneda().name(),
                            "Prima poliza " + poliza.numero() + " cuota " + cuota.numeroCuota(),
                            comando.claveIdempotencia()));

            if (resultado.exitosa()) {
                cuota.aplicar(resultado.referencia(), LocalDate.now(), comando.claveIdempotencia());
                if (poliza.estado() == EstadoPoliza.SUSPENDIDA) {
                    poliza.rehabilitar();
                    polizaRepository.guardar(poliza);
                }
                publicador.publicar(new PrimaDebitada(poliza.id().toString(), cuota.id().toString(),
                        cuota.numeroCuota(), cuota.monto().toString(), resultado.referencia(), Instant.now()));
            } else {
                cuota.rechazar(resultado.mensaje(), comando.claveIdempotencia());
                if (poliza.estado() == EstadoPoliza.VIGENTE && cuota.estaEnMoraA(LocalDate.now())) {
                    poliza.suspenderPorMora();
                    polizaRepository.guardar(poliza);
                }
                publicador.publicar(new PrimaRechazada(poliza.id().toString(), cuota.id().toString(),
                        cuota.numeroCuota(), resultado.mensaje(), Instant.now()));
                notificarRechazo(poliza, cuota, resultado);
            }

            return PagoResponse.desde(pagoRepository.guardar(cuota));
        });
    }

    @Override
    public List<PagoResponse> porPoliza(UUID polizaId) {
        return pagoRepository.buscarPorPoliza(polizaId).stream()
                .map(PagoResponse::desde)
                .toList();
    }

    private PagoPrima resolverCuota(DebitarPrimaCommand comando, Poliza poliza) {
        if (comando.numeroCuota() != null) {
            return pagoRepository.buscarPorPolizaYCuota(poliza.id(), comando.numeroCuota())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Cuota", comando.numeroCuota()));
        }
        return pagoRepository.buscarPrimeraCuotaPendiente(poliza.id())
                .orElseThrow(() -> new ReglaNegocioException("La poliza " + poliza.numero()
                        + " no tiene cuotas pendientes de pago"));
    }

    private void notificarRechazo(Poliza poliza, PagoPrima cuota, CoreBancarioPort.ResultadoTransaccion resultado) {
        clienteRepository.buscarPorId(poliza.clienteId()).ifPresent(cliente ->
                notificaciones.enviar(new NotificacionPort.Notificacion(cliente.correo(),
                        "No pudimos debitar la prima de su poliza " + poliza.numero(),
                        "La cuota " + cuota.numeroCuota() + " por " + cuota.monto()
                                + " fue rechazada: " + resultado.mensaje()
                                + ". Regularice el pago para mantener su cobertura activa.",
                        NotificacionPort.Canal.CORREO)));
    }
}
