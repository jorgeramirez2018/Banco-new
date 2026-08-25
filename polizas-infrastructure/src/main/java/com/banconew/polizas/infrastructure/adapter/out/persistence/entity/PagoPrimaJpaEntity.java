package com.banconew.polizas.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "pagos_prima",
        indexes = @Index(name = "idx_pago_poliza", columnList = "poliza_id"),
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_pago_poliza_cuota", columnNames = {"poliza_id", "numero_cuota"}),
                @UniqueConstraint(name = "uk_pago_idempotencia", columnNames = {"clave_idempotencia"})
        })
public class PagoPrimaJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "poliza_id", nullable = false)
    private UUID polizaId;

    @Column(name = "numero_cuota", nullable = false)
    private int numeroCuota;

    @Column(name = "monto", nullable = false, precision = 19, scale = 2)
    private BigDecimal monto;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda;

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "referencia_debito", length = 60)
    private String referenciaDebito;

    @Column(name = "fecha_aplicacion")
    private LocalDate fechaAplicacion;

    @Column(name = "clave_idempotencia", length = 80)
    private String claveIdempotencia;

    @Column(name = "motivo_rechazo", length = 255)
    private String motivoRechazo;

    protected PagoPrimaJpaEntity() {
    }

    public PagoPrimaJpaEntity(UUID id, UUID polizaId, int numeroCuota, BigDecimal monto, String moneda,
                              LocalDate fechaVencimiento, String estado, String referenciaDebito,
                              LocalDate fechaAplicacion, String claveIdempotencia, String motivoRechazo) {
        this.id = id;
        this.polizaId = polizaId;
        this.numeroCuota = numeroCuota;
        this.monto = monto;
        this.moneda = moneda;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = estado;
        this.referenciaDebito = referenciaDebito;
        this.fechaAplicacion = fechaAplicacion;
        this.claveIdempotencia = claveIdempotencia;
        this.motivoRechazo = motivoRechazo;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPolizaId() {
        return polizaId;
    }

    public int getNumeroCuota() {
        return numeroCuota;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getMoneda() {
        return moneda;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public String getEstado() {
        return estado;
    }

    public String getReferenciaDebito() {
        return referenciaDebito;
    }

    public LocalDate getFechaAplicacion() {
        return fechaAplicacion;
    }

    public String getClaveIdempotencia() {
        return claveIdempotencia;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }
}
