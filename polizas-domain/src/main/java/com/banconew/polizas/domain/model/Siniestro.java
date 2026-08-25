package com.banconew.polizas.domain.model;

import com.banconew.polizas.domain.exception.EstadoInvalidoException;
import com.banconew.polizas.domain.exception.ReglaNegocioException;
import com.banconew.polizas.domain.model.vo.Dinero;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** Agregado que representa la reclamacion presentada por el asegurado. */
public class Siniestro {

    private static final int DIAS_MAXIMOS_PARA_REPORTAR = 30;

    private final UUID id;
    private final String numeroCaso;
    private final UUID polizaId;
    private final LocalDate fechaOcurrencia;
    private final LocalDate fechaReporte;
    private final String descripcion;
    private final Dinero montoReclamado;

    private EstadoSiniestro estado;
    private Dinero montoAprobado;
    private String motivoDecision;

    public Siniestro(UUID id, String numeroCaso, UUID polizaId, LocalDate fechaOcurrencia, LocalDate fechaReporte,
                     String descripcion, Dinero montoReclamado, EstadoSiniestro estado,
                     Dinero montoAprobado, String motivoDecision) {
        this.id = Objects.requireNonNull(id, "El identificador del siniestro es obligatorio");
        this.numeroCaso = Objects.requireNonNull(numeroCaso, "El numero de caso es obligatorio");
        this.polizaId = Objects.requireNonNull(polizaId, "La poliza es obligatoria");
        this.fechaOcurrencia = Objects.requireNonNull(fechaOcurrencia, "La fecha de ocurrencia es obligatoria");
        this.fechaReporte = Objects.requireNonNull(fechaReporte, "La fecha de reporte es obligatoria");
        this.descripcion = Objects.requireNonNull(descripcion, "La descripcion es obligatoria");
        this.montoReclamado = Objects.requireNonNull(montoReclamado, "El monto reclamado es obligatorio");
        this.estado = Objects.requireNonNull(estado, "El estado es obligatorio");
        this.montoAprobado = montoAprobado;
        this.motivoDecision = motivoDecision;
    }

    public static Siniestro reportar(UUID polizaId, String numeroCaso, LocalDate fechaOcurrencia,
                                     LocalDate fechaReporte, String descripcion, Dinero montoReclamado) {
        if (fechaOcurrencia.isAfter(fechaReporte)) {
            throw new ReglaNegocioException("La fecha de ocurrencia no puede ser posterior al reporte");
        }
        if (fechaOcurrencia.plusDays(DIAS_MAXIMOS_PARA_REPORTAR).isBefore(fechaReporte)) {
            throw new ReglaNegocioException("El siniestro debe reportarse dentro de los "
                    + DIAS_MAXIMOS_PARA_REPORTAR + " dias siguientes a su ocurrencia");
        }
        return new Siniestro(UUID.randomUUID(), numeroCaso, polizaId, fechaOcurrencia, fechaReporte,
                descripcion, montoReclamado, EstadoSiniestro.REPORTADO, null, null);
    }

    public void enviarAAnalisis() {
        exigirEstado(EstadoSiniestro.REPORTADO, "enviar a analisis");
        this.estado = EstadoSiniestro.EN_ANALISIS;
    }

    public void aprobar(Dinero montoIndemnizacion, String sustento) {
        exigirEstado(EstadoSiniestro.EN_ANALISIS, "aprobar");
        if (montoIndemnizacion.esMayorQue(montoReclamado)) {
            throw new ReglaNegocioException("El monto aprobado no puede superar el reclamado");
        }
        this.montoAprobado = montoIndemnizacion;
        this.motivoDecision = sustento;
        this.estado = EstadoSiniestro.APROBADO;
    }

    public void rechazar(String motivo) {
        exigirEstado(EstadoSiniestro.EN_ANALISIS, "rechazar");
        if (motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("El rechazo exige un motivo");
        }
        this.motivoDecision = motivo;
        this.estado = EstadoSiniestro.RECHAZADO;
    }

    public void marcarPagado() {
        exigirEstado(EstadoSiniestro.APROBADO, "pagar");
        this.estado = EstadoSiniestro.PAGADO;
    }

    private void exigirEstado(EstadoSiniestro esperado, String operacion) {
        if (this.estado != esperado) {
            throw new EstadoInvalidoException("No se puede " + operacion + " un siniestro en estado " + estado);
        }
    }

    public UUID id() {
        return id;
    }

    public String numeroCaso() {
        return numeroCaso;
    }

    public UUID polizaId() {
        return polizaId;
    }

    public LocalDate fechaOcurrencia() {
        return fechaOcurrencia;
    }

    public LocalDate fechaReporte() {
        return fechaReporte;
    }

    public String descripcion() {
        return descripcion;
    }

    public Dinero montoReclamado() {
        return montoReclamado;
    }

    public EstadoSiniestro estado() {
        return estado;
    }

    public Dinero montoAprobado() {
        return montoAprobado;
    }

    public String motivoDecision() {
        return motivoDecision;
    }
}
