package com.banconew.polizas.domain.model;

/** Frecuencia con la que se cobra la prima. */
public enum Periodicidad {
    MENSUAL(12),
    TRIMESTRAL(4),
    SEMESTRAL(2),
    ANUAL(1);

    private final int cuotasPorAnio;

    Periodicidad(int cuotasPorAnio) {
        this.cuotasPorAnio = cuotasPorAnio;
    }

    public int cuotasPorAnio() {
        return cuotasPorAnio;
    }

    public int mesesEntreCuotas() {
        return 12 / cuotasPorAnio;
    }
}
