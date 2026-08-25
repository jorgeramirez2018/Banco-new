package com.banconew.polizas.domain.model;

import com.banconew.polizas.domain.exception.EstadoInvalidoException;
import com.banconew.polizas.domain.model.vo.Dinero;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Cuota de prima asociada a una poliza.
 * La clave de idempotencia evita duplicar el debito ante reintentos del cliente o de la red.
 */
public class PagoPrima {

    private final UUID id;
    private final UUID polizaId;
    private final int numeroCuota;
    private final Dinero monto;
    private final LocalDate fechaVencimiento;

    private String claveIdempotencia;
    private EstadoPago estado;
    private String referenciaDebito;
    private LocalDate fechaAplicacion;
    private String motivoRechazo;

    public PagoPrima(UUID id, UUID polizaId, int numeroCuota, Dinero monto, LocalDate fechaVencimiento,
                     EstadoPago estado, String referenciaDebito, LocalDate fechaAplicacion,
                     String claveIdempotencia, String motivoRechazo) {
        this.id = Objects.requireNonNull(id, "El identificador del pago es obligatorio");
        this.polizaId = Objects.requireNonNull(polizaId, "La poliza es obligatoria");
        this.numeroCuota = numeroCuota;
        this.monto = Objects.requireNonNull(monto, "El monto es obligatorio");
        this.fechaVencimiento = Objects.requireNonNull(fechaVencimiento, "La fecha de vencimiento es obligatoria");
        this.estado = Objects.requireNonNull(estado, "El estado es obligatorio");
        this.referenciaDebito = referenciaDebito;
        this.fechaAplicacion = fechaAplicacion;
        this.claveIdempotencia = claveIdempotencia;
        this.motivoRechazo = motivoRechazo;
    }

    public static PagoPrima programar(UUID polizaId, int numeroCuota, Dinero monto, LocalDate fechaVencimiento) {
        return new PagoPrima(UUID.randomUUID(), polizaId, numeroCuota, monto, fechaVencimiento,
                EstadoPago.PENDIENTE, null, null, null, null);
    }

    public void aplicar(String referencia, LocalDate fecha, String claveIdempotencia) {
        if (estado == EstadoPago.APLICADO) {
            throw new EstadoInvalidoException("La cuota " + numeroCuota + " ya fue aplicada");
        }
        this.estado = EstadoPago.APLICADO;
        this.referenciaDebito = referencia;
        this.fechaAplicacion = fecha;
        this.claveIdempotencia = claveIdempotencia;
        this.motivoRechazo = null;
    }

    public void rechazar(String motivo, String claveIdempotencia) {
        if (estado == EstadoPago.APLICADO) {
            throw new EstadoInvalidoException("No se puede rechazar una cuota ya aplicada");
        }
        this.estado = EstadoPago.RECHAZADO;
        this.claveIdempotencia = claveIdempotencia;
        this.motivoRechazo = motivo;
    }

    public boolean estaEnMoraA(LocalDate fecha) {
        return estado != EstadoPago.APLICADO && fecha.isAfter(fechaVencimiento);
    }

    public UUID id() {
        return id;
    }

    public UUID polizaId() {
        return polizaId;
    }

    public int numeroCuota() {
        return numeroCuota;
    }

    public Dinero monto() {
        return monto;
    }

    public LocalDate fechaVencimiento() {
        return fechaVencimiento;
    }

    public EstadoPago estado() {
        return estado;
    }

    public String referenciaDebito() {
        return referenciaDebito;
    }

    public LocalDate fechaAplicacion() {
        return fechaAplicacion;
    }

    public String claveIdempotencia() {
        return claveIdempotencia;
    }

    public String motivoRechazo() {
        return motivoRechazo;
    }
}
