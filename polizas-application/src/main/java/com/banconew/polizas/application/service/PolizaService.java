package com.banconew.polizas.application.service;

import com.banconew.polizas.application.dto.PolizaResponse;
import com.banconew.polizas.application.port.in.CancelarPolizaUseCase;
import com.banconew.polizas.application.port.in.ConsultarPolizaUseCase;
import com.banconew.polizas.application.port.in.EmitirPolizaUseCase;
import com.banconew.polizas.application.port.in.RenovarPolizaUseCase;
import com.banconew.polizas.application.port.out.ClienteRepositoryPort;
import com.banconew.polizas.application.port.out.CoreBancarioPort;
import com.banconew.polizas.application.port.out.GestorTransaccional;
import com.banconew.polizas.application.port.out.NotificacionPort;
import com.banconew.polizas.application.port.out.PagoPrimaRepositoryPort;
import com.banconew.polizas.application.port.out.PolizaRepositoryPort;
import com.banconew.polizas.application.port.out.ProductoSeguroRepositoryPort;
import com.banconew.polizas.application.port.out.PublicadorEventosPort;
import com.banconew.polizas.domain.event.PolizaCancelada;
import com.banconew.polizas.domain.event.PolizaEmitida;
import com.banconew.polizas.domain.event.PolizaRenovada;
import com.banconew.polizas.domain.exception.RecursoNoEncontradoException;
import com.banconew.polizas.domain.exception.ReglaNegocioException;
import com.banconew.polizas.domain.model.Cliente;
import com.banconew.polizas.domain.model.FormaPago;
import com.banconew.polizas.domain.model.PagoPrima;
import com.banconew.polizas.domain.model.Poliza;
import com.banconew.polizas.domain.model.ProductoSeguro;
import com.banconew.polizas.domain.model.vo.Dinero;
import com.banconew.polizas.domain.model.vo.NumeroPoliza;
import com.banconew.polizas.domain.service.PolizaFactory;
import com.banconew.polizas.domain.service.SelectorCalculadoraPrima;
import com.banconew.polizas.domain.service.SolicitudCotizacion;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Caso de uso central del contrato de seguro: emision, consulta, cancelacion y renovacion.
 * Toda escritura ocurre dentro de una transaccion delimitada por el puerto GestorTransaccional.
 */
public class PolizaService implements EmitirPolizaUseCase, ConsultarPolizaUseCase,
        CancelarPolizaUseCase, RenovarPolizaUseCase {

    private final PolizaRepositoryPort polizaRepository;
    private final ClienteRepositoryPort clienteRepository;
    private final ProductoSeguroRepositoryPort productoRepository;
    private final PagoPrimaRepositoryPort pagoRepository;
    private final CoreBancarioPort coreBancario;
    private final NotificacionPort notificaciones;
    private final PublicadorEventosPort publicador;
    private final PolizaFactory polizaFactory;
    private final SelectorCalculadoraPrima selectorCalculadoraPrima;
    private final GestorTransaccional transacciones;

    public PolizaService(PolizaRepositoryPort polizaRepository,
                         ClienteRepositoryPort clienteRepository,
                         ProductoSeguroRepositoryPort productoRepository,
                         PagoPrimaRepositoryPort pagoRepository,
                         CoreBancarioPort coreBancario,
                         NotificacionPort notificaciones,
                         PublicadorEventosPort publicador,
                         PolizaFactory polizaFactory,
                         SelectorCalculadoraPrima selectorCalculadoraPrima,
                         GestorTransaccional transacciones) {
        this.polizaRepository = polizaRepository;
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
        this.pagoRepository = pagoRepository;
        this.coreBancario = coreBancario;
        this.notificaciones = notificaciones;
        this.publicador = publicador;
        this.polizaFactory = polizaFactory;
        this.selectorCalculadoraPrima = selectorCalculadoraPrima;
        this.transacciones = transacciones;
    }

    @Override
    public PolizaResponse emitir(UUID polizaId) {
        return transacciones.enTransaccion(() -> {
            Poliza poliza = obtener(polizaId);
            Cliente cliente = obtenerCliente(poliza.clienteId());

            if (poliza.formaPago() == FormaPago.DEBITO_AUTOMATICO) {
                CoreBancarioPort.CuentaBancaria cuenta = coreBancario.consultarCuenta(poliza.cuentaDebito());
                if (!cuenta.activa()) {
                    throw new ReglaNegocioException("No se puede emitir: la cuenta de debito no esta activa");
                }
            }

            poliza.emitir(LocalDate.now());
            Poliza emitida = polizaRepository.guardar(poliza);

            List<PagoPrima> plan = polizaFactory.generarPlanDeCuotas(emitida);
            pagoRepository.guardarTodos(plan);

            publicador.publicar(new PolizaEmitida(emitida.id().toString(), emitida.numero().valor(),
                    emitida.clienteId().toString(), emitida.primaAnual().toString(), Instant.now()));

            notificaciones.enviar(new NotificacionPort.Notificacion(cliente.correo(),
                    "Su poliza " + emitida.numero() + " fue emitida",
                    "Estimado " + cliente.nombreCompleto() + ", su poliza quedo vigente desde el "
                            + emitida.vigencia().inicio() + " hasta el " + emitida.vigencia().fin()
                            + ". Prima anual: " + emitida.primaAnual() + ".",
                    NotificacionPort.Canal.CORREO));

            return PolizaResponse.desde(emitida);
        });
    }

    @Override
    public PolizaResponse cancelar(UUID polizaId, String motivo) {
        return transacciones.enTransaccion(() -> {
            Poliza poliza = obtener(polizaId);
            poliza.cancelar(motivo);
            Poliza cancelada = polizaRepository.guardar(poliza);

            publicador.publicar(new PolizaCancelada(cancelada.id().toString(), cancelada.numero().valor(),
                    motivo, Instant.now()));
            return PolizaResponse.desde(cancelada);
        });
    }

    @Override
    public PolizaResponse renovar(UUID polizaId) {
        return transacciones.enTransaccion(() -> {
            Poliza vigente = obtener(polizaId);
            Cliente cliente = obtenerCliente(vigente.clienteId());
            ProductoSeguro producto = productoRepository.buscarPorId(vigente.productoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto", vigente.productoId()));

            Dinero primaRenovacion = selectorCalculadoraPrima.cotizar(new SolicitudCotizacion(
                    producto, cliente, vigente.sumaAsegurada(), LocalDate.now(), Map.of()));

            LocalDate inicioSucesora = vigente.vigencia().fin();
            long consecutivo = polizaRepository.siguienteConsecutivo(inicioSucesora.getYear());
            NumeroPoliza numeroNuevo = NumeroPoliza.generar(inicioSucesora.getYear(), consecutivo);

            Poliza sucesora = vigente.renovar(numeroNuevo, primaRenovacion, producto.plazoMeses(), LocalDate.now());
            polizaRepository.guardar(vigente);
            Poliza guardada = polizaRepository.guardar(sucesora);

            publicador.publicar(new PolizaRenovada(vigente.id().toString(), guardada.id().toString(),
                    guardada.numero().valor(), Instant.now()));

            notificaciones.enviar(new NotificacionPort.Notificacion(cliente.correo(),
                    "Renovacion de su poliza " + vigente.numero(),
                    "Se genero la poliza " + guardada.numero() + " con prima anual " + primaRenovacion
                            + ". Confirme la emision desde su banca digital.",
                    NotificacionPort.Canal.CORREO));

            return PolizaResponse.desde(guardada);
        });
    }

    @Override
    public PolizaResponse porId(UUID polizaId) {
        return PolizaResponse.desde(obtener(polizaId));
    }

    @Override
    public PolizaResponse porNumero(String numeroPoliza) {
        return polizaRepository.buscarPorNumero(numeroPoliza)
                .map(PolizaResponse::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("Poliza", numeroPoliza));
    }

    @Override
    public List<PolizaResponse> porCliente(UUID clienteId) {
        return polizaRepository.buscarPorCliente(clienteId).stream()
                .map(PolizaResponse::desde)
                .toList();
    }

    private Poliza obtener(UUID polizaId) {
        return polizaRepository.buscarPorId(polizaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Poliza", polizaId));
    }

    private Cliente obtenerCliente(UUID clienteId) {
        return clienteRepository.buscarPorId(clienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente", clienteId));
    }
}
