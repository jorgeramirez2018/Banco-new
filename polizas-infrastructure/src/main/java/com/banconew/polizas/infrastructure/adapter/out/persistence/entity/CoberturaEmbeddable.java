package com.banconew.polizas.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public class CoberturaEmbeddable {

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "limite_asegurado", nullable = false, precision = 19, scale = 2)
    private BigDecimal limiteAsegurado;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda;

    @Column(name = "deducible_porcentaje", nullable = false, precision = 5, scale = 4)
    private BigDecimal deduciblePorcentaje;

    protected CoberturaEmbeddable() {
    }

    public CoberturaEmbeddable(String nombre, BigDecimal limiteAsegurado, String moneda, BigDecimal deduciblePorcentaje) {
        this.nombre = nombre;
        this.limiteAsegurado = limiteAsegurado;
        this.moneda = moneda;
        this.deduciblePorcentaje = deduciblePorcentaje;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getLimiteAsegurado() {
        return limiteAsegurado;
    }

    public String getMoneda() {
        return moneda;
    }

    public BigDecimal getDeduciblePorcentaje() {
        return deduciblePorcentaje;
    }
}
