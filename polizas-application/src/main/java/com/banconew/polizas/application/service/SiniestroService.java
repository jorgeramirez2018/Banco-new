package com.banconew.polizas.application.service;

import com.banconew.polizas.application.dto.DecidirSiniestroCommand;
import com.banconew.polizas.application.dto.ReportarSiniestroCommand;
import com.banconew.polizas.application.dto.SiniestroResponse;
import com.banconew.polizas.application.port.in.GestionarSiniestroUseCase;
import com.banconew.polizas.application.port.in.ReportarSiniestroUseCase;
import com.banconew.polizas.application.port.out.ClienteRepositoryPort;
import com.banconew.polizas.application.port.out.CoreBancarioPort;
import com.banconew.polizas.application.port.out.GestorTransaccional;
import com.banconew.polizas.application.port.out.NotificacionPort;
import com.banconew.polizas.application.port.out.PolizaRepositoryPort;
import com.banconew.polizas.application.port.out.PublicadorEventosPort;
import com.banconew.polizas.application.port.out.SiniestroRepositoryPort;
import com.banconew.polizas.domain.event.SiniestroReportado;
import com.banconew.polizas.domain.event.SiniestroResuelto;
import com.banconew.polizas.domain.exception.RecursoNoEncontradoException;
import com.banconew.polizas.domain.exception.ReglaNegocioException;
import com.banconew.polizas.domain.model.Cliente;
import com.banconew.polizas.domain.model.Poliza;
import com.banconew.polizas.domain.model.Siniestro;
import com.banconew.polizas.domain.model.vo.Dinero;
import com.banconew.polizas.domain.model.vo.Moneda;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Caso de uso de siniestros. La validacion de cobertura y de suma asegurada se delega
 * al agregado Poliza, que es el unico que conoce esas reglas.
 */
public class SiniestroService implements ReportarSiniestroUseCase, GestionarSiniestroUseCase {

    private final SiniestroRepositoryPort siniestroRepository;
    private final PolizaRepositoryPort polizaRepository;
    private final ClienteRepositoryPort clienteRepository;
    private final CoreBancarioPort coreBancario;
    private final NotificacionPort notificaciones;
    private final PublicadorEventosPort publicador;
    private final GestorTransaccional transacciones;

    public SiniestroService(SiniestroRepositoryPort siniestroRepository,
                            PolizaRepositoryPort polizaRepository,
                            ClienteRepositoryPort clienteRepository,
                            CoreBancarioPort coreBancario,
                            NotificacionPort notificaciones,
                            PublicadorEventosPort publicador,
                            GestorTransaccional transacciones) {
        this.siniestroRepository = siniestroRepository;
        this.polizaRepository = polizaRepository;
        this.clienteRepository = clienteRepository;
        this.coreBancario = coreBancario;
        this.notificaciones = notificaciones;
        this.publicador = publicador;
        this.transacciones = transacciones;
    }

    @Override
    public SiniestroResponse reportar(ReportarSiniestroCommand comando) {
        return transacciones.enTransaccion(() -> {
            Poliza poliza = obtenerPoliza(comando.polizaId());
            Dinero montoReclamado = Dinero.de(comando.montoReclamado(), Moneda.COP);

            poliza.validarCoberturaEn(comando.fechaOcurrencia());
            poliza.validarMontoReclamado(montoReclamado);

            String numeroCaso = generarNumeroCaso(comando.fechaOcurrencia().getYear());
            Siniestro siniestro = Siniestro.reportar(poliza.id(), numeroCaso, comando.fechaOcurrencia(),
                    LocalDate.now(), comando.descripcion(), montoReclamado);
            Siniestro guardado = siniestroRepository.guardar(siniestro);

            publicador.publicar(new SiniestroReportado(guardado.id().toString(), guardado.numeroCaso(),
                    poliza.id().toString(), montoReclamado.toString(), Instant.now()));

            clienteRepository.buscarPorId(poliza.clienteId()).ifPresent(cliente ->
                    notificaciones.enviar(new NotificacionPort.Notificacion(cliente.correo(),
                            "Recibimos su aviso de siniestro " + numeroCaso,
                            "Su reclamacion sobre la poliza " + poliza.numero()
                                    + " quedo radicada con el caso " + numeroCaso + ".",
                            NotificacionPort.Canal.CORREO)));

            return SiniestroResponse.desde(guardado);
        });
    }

    @Override
    public SiniestroResponse enviarAAnalisis(UUID siniestroId) {
        return transacciones.enTransaccion(() -> {
            Siniestro siniestro = obtenerSiniestro(siniestroId);
            siniestro.enviarAAnalisis();
            return SiniestroResponse.desde(siniestroRepository.guardar(siniestro));
        });
    }

    @Override
    public SiniestroResponse decidir(DecidirSiniestroCommand comando) {
        return transacciones.enTransaccion(() -> {
            Siniestro siniestro = obtenerSiniestro(comando.siniestroId());

            if (comando.aprobado()) {
                if (comando.montoAprobado() == null) {
                    throw new ReglaNegocioException("La aprobacion exige un monto de indemnizacion");
                }
                siniestro.aprobar(Dinero.de(comando.montoAprobado(), Moneda.COP), comando.sustento());
            } else {
                siniestro.rechazar(comando.sustento());
            }

            Siniestro resuelto = siniestroRepository.guardar(siniestro);
            publicador.publicar(new SiniestroResuelto(resuelto.id().toString(), resuelto.numeroCaso(),
                    resuelto.polizaId().toString(), resuelto.estado().name(),
                    resuelto.montoAprobado() == null ? "0" : resuelto.montoAprobado().toString(), Instant.now()));

            return SiniestroResponse.desde(resuelto);
        });
    }

    @Override
    public SiniestroResponse pagarIndemnizacion(UUID siniestroId) {
        return transacciones.enTransaccion(() -> {
            Siniestro siniestro = obtenerSiniestro(siniestroId);
            Poliza poliza = obtenerPoliza(siniestro.polizaId());
            Cliente cliente = clienteRepository.buscarPorId(poliza.clienteId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Cliente", poliza.clienteId()));

            CoreBancarioPort.ResultadoTransaccion resultado = coreBancario.abonar(
                    new CoreBancarioPort.OrdenAbono(cliente.cuentaBancaria(),
                            siniestro.montoAprobado().valor(), siniestro.montoAprobado().moneda().name(),
                            "Indemnizacion siniestro " + siniestro.numeroCaso(),
                            "IND-" + siniestro.id()));

            if (!resultado.exitosa()) {
                throw new ReglaNegocioException("El core bancario rechazo el abono: " + resultado.mensaje());
            }

            siniestro.marcarPagado();
            Siniestro pagado = siniestroRepository.guardar(siniestro);

            notificaciones.enviar(new NotificacionPort.Notificacion(cliente.correo(),
                    "Indemnizacion pagada del caso " + pagado.numeroCaso(),
                    "Abonamos " + pagado.montoAprobado() + " a su cuenta. Referencia " + resultado.referencia() + ".",
                    NotificacionPort.Canal.CORREO));

            return SiniestroResponse.desde(pagado);
        });
    }

    @Override
    public SiniestroResponse porId(UUID siniestroId) {
        return SiniestroResponse.desde(obtenerSiniestro(siniestroId));
    }

    private String generarNumeroCaso(int anio) {
        return String.format("SIN-%04d-%06d", anio, siniestroRepository.siguienteConsecutivoCaso(anio));
    }

    private Poliza obtenerPoliza(UUID polizaId) {
        return polizaRepository.buscarPorId(polizaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Poliza", polizaId));
    }

    private Siniestro obtenerSiniestro(UUID siniestroId) {
        return siniestroRepository.buscarPorId(siniestroId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Siniestro", siniestroId));
    }
}
