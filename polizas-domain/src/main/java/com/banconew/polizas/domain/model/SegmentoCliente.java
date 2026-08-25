package com.banconew.polizas.domain.model;

import java.math.BigDecimal;

/** Segmento comercial del cliente, con el descuento que otorga sobre la prima. */
public enum SegmentoCliente {
    ESTANDAR(BigDecimal.ZERO),
    PREFERENTE(new BigDecimal("0.05")),
    PATRIMONIAL(new BigDecimal("0.10"));

    private final BigDecimal descuento;

    SegmentoCliente(BigDecimal descuento) {
        this.descuento = descuento;
    }

    public BigDecimal descuento() {
        return descuento;
    }

    public BigDecimal factorDescuento() {
        return BigDecimal.ONE.subtract(descuento);
    }
}
