package com.banconew.polizas.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "productos_seguro")
public class ProductoSeguroJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "codigo", nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "ramo", nullable = false, length = 30)
    private String ramo;

    @Column(name = "tasa_base_por_mil", nullable = false, precision = 10, scale = 4)
    private BigDecimal tasaBasePorMil;

    @Column(name = "suma_minima", nullable = false, precision = 19, scale = 2)
    private BigDecimal sumaMinima;

    @Column(name = "suma_maxima", nullable = false, precision = 19, scale = 2)
    private BigDecimal sumaMaxima;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda;

    @Column(name = "plazo_meses", nullable = false)
    private int plazoMeses;

    @Column(name = "activo", nullable = false)
    private boolean activo;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "producto_coberturas",
            joinColumns = @JoinColumn(name = "producto_id", foreignKey = @jakarta.persistence.ForeignKey(name = "fk_cobertura_producto")))
    private List<CoberturaEmbeddable> coberturas = new ArrayList<>();

    protected ProductoSeguroJpaEntity() {
    }

    public ProductoSeguroJpaEntity(UUID id, String codigo, String nombre, String ramo, BigDecimal tasaBasePorMil,
                                   BigDecimal sumaMinima, BigDecimal sumaMaxima, String moneda, int plazoMeses,
                                   boolean activo, List<CoberturaEmbeddable> coberturas) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.ramo = ramo;
        this.tasaBasePorMil = tasaBasePorMil;
        this.sumaMinima = sumaMinima;
        this.sumaMaxima = sumaMaxima;
        this.moneda = moneda;
        this.plazoMeses = plazoMeses;
        this.activo = activo;
        this.coberturas = new ArrayList<>(coberturas);
    }

    public UUID getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRamo() {
        return ramo;
    }

    public BigDecimal getTasaBasePorMil() {
        return tasaBasePorMil;
    }

    public BigDecimal getSumaMinima() {
        return sumaMinima;
    }

    public BigDecimal getSumaMaxima() {
        return sumaMaxima;
    }

    public String getMoneda() {
        return moneda;
    }

    public int getPlazoMeses() {
        return plazoMeses;
    }

    public boolean isActivo() {
        return activo;
    }

    public List<CoberturaEmbeddable> getCoberturas() {
        return coberturas;
    }
}
