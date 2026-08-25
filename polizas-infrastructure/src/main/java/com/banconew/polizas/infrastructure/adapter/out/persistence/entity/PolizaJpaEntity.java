package com.banconew.polizas.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "polizas", indexes = {
        @Index(name = "idx_poliza_cliente", columnList = "cliente_id"),
        @Index(name = "idx_poliza_numero", columnList = "numero_poliza")
})
public class PolizaJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "numero_poliza", nullable = false, unique = true, length = 20)
    private String numeroPoliza;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Column(name = "producto_id", nullable = false)
    private UUID productoId;

    @Column(name = "ramo", nullable = false, length = 30)
    private String ramo;

    @Column(name = "suma_asegurada", nullable = false, precision = 19, scale = 2)
    private BigDecimal sumaAsegurada;

    @Column(name = "prima_anual", nullable = false, precision = 19, scale = 2)
    private BigDecimal primaAnual;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda;

    @Column(name = "inicio_vigencia", nullable = false)
    private LocalDate inicioVigencia;

    @Column(name = "fin_vigencia", nullable = false)
    private LocalDate finVigencia;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "forma_pago", nullable = false, length = 30)
    private String formaPago;

    @Column(name = "periodicidad", nullable = false, length = 20)
    private String periodicidad;

    @Column(name = "cuenta_debito", length = 20)
    private String cuentaDebito;

    @Column(name = "creada_en", nullable = false)
    private Instant creadaEn;

    @Column(name = "motivo_cancelacion", length = 255)
    private String motivoCancelacion;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "poliza_coberturas",
            joinColumns = @JoinColumn(name = "poliza_id", foreignKey = @jakarta.persistence.ForeignKey(name = "fk_cobertura_poliza")))
    private List<CoberturaEmbeddable> coberturas = new ArrayList<>();

    @Version
    @Column(name = "version")
    private Long version;

    protected PolizaJpaEntity() {
    }

    public PolizaJpaEntity(UUID id, String numeroPoliza, UUID clienteId, UUID productoId, String ramo,
                           BigDecimal sumaAsegurada, BigDecimal primaAnual, String moneda,
                           LocalDate inicioVigencia, LocalDate finVigencia, String estado, String formaPago,
                           String periodicidad, String cuentaDebito, Instant creadaEn, String motivoCancelacion,
                           List<CoberturaEmbeddable> coberturas) {
        this.id = id;
        this.numeroPoliza = numeroPoliza;
        this.clienteId = clienteId;
        this.productoId = productoId;
        this.ramo = ramo;
        this.sumaAsegurada = sumaAsegurada;
        this.primaAnual = primaAnual;
        this.moneda = moneda;
        this.inicioVigencia = inicioVigencia;
        this.finVigencia = finVigencia;
        this.estado = estado;
        this.formaPago = formaPago;
        this.periodicidad = periodicidad;
        this.cuentaDebito = cuentaDebito;
        this.creadaEn = creadaEn;
        this.motivoCancelacion = motivoCancelacion;
        this.coberturas = new ArrayList<>(coberturas);
    }

    public UUID getId() {
        return id;
    }

    public String getNumeroPoliza() {
        return numeroPoliza;
    }

    public UUID getClienteId() {
        return clienteId;
    }

    public UUID getProductoId() {
        return productoId;
    }

    public String getRamo() {
        return ramo;
    }

    public BigDecimal getSumaAsegurada() {
        return sumaAsegurada;
    }

    public BigDecimal getPrimaAnual() {
        return primaAnual;
    }

    public String getMoneda() {
        return moneda;
    }

    public LocalDate getInicioVigencia() {
        return inicioVigencia;
    }

    public LocalDate getFinVigencia() {
        return finVigencia;
    }

    public String getEstado() {
        return estado;
    }

    public String getFormaPago() {
        return formaPago;
    }

    public String getPeriodicidad() {
        return periodicidad;
    }

    public String getCuentaDebito() {
        return cuentaDebito;
    }

    public Instant getCreadaEn() {
        return creadaEn;
    }

    public String getMotivoCancelacion() {
        return motivoCancelacion;
    }

    public List<CoberturaEmbeddable> getCoberturas() {
        return coberturas;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
