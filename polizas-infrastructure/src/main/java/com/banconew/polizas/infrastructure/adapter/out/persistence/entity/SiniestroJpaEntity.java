package com.banconew.polizas.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "siniestros", indexes = @Index(name = "idx_siniestro_poliza", columnList = "poliza_id"))
public class SiniestroJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "numero_caso", nullable = false, unique = true, length = 20)
    private String numeroCaso;

    @Column(name = "poliza_id", nullable = false)
    private UUID polizaId;

    @Column(name = "fecha_ocurrencia", nullable = false)
    private LocalDate fechaOcurrencia;

    @Column(name = "fecha_reporte", nullable = false)
    private LocalDate fechaReporte;

    @Column(name = "descripcion", nullable = false, length = 1000)
    private String descripcion;

    @Column(name = "monto_reclamado", nullable = false, precision = 19, scale = 2)
    private BigDecimal montoReclamado;

    @Column(name = "monto_aprobado", precision = 19, scale = 2)
    private BigDecimal montoAprobado;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "motivo_decision", length = 500)
    private String motivoDecision;

    protected SiniestroJpaEntity() {
    }

    public SiniestroJpaEntity(UUID id, String numeroCaso, UUID polizaId, LocalDate fechaOcurrencia,
                              LocalDate fechaReporte, String descripcion, BigDecimal montoReclamado,
                              BigDecimal montoAprobado, String moneda, String estado, String motivoDecision) {
        this.id = id;
        this.numeroCaso = numeroCaso;
        this.polizaId = polizaId;
        this.fechaOcurrencia = fechaOcurrencia;
        this.fechaReporte = fechaReporte;
        this.descripcion = descripcion;
        this.montoReclamado = montoReclamado;
        this.montoAprobado = montoAprobado;
        this.moneda = moneda;
        this.estado = estado;
        this.motivoDecision = motivoDecision;
    }

    public UUID getId() {
        return id;
    }

    public String getNumeroCaso() {
        return numeroCaso;
    }

    public UUID getPolizaId() {
        return polizaId;
    }

    public LocalDate getFechaOcurrencia() {
        return fechaOcurrencia;
    }

    public LocalDate getFechaReporte() {
        return fechaReporte;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getMontoReclamado() {
        return montoReclamado;
    }

    public BigDecimal getMontoAprobado() {
        return montoAprobado;
    }

    public String getMoneda() {
        return moneda;
    }

    public String getEstado() {
        return estado;
    }

    public String getMotivoDecision() {
        return motivoDecision;
    }
}
