package com.banconew.polizas.domain.model.vo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Ventana temporal durante la cual la poliza otorga cobertura. */
public record PeriodoVigencia(LocalDate inicio, LocalDate fin) {

    public PeriodoVigencia {
        Objects.requireNonNull(inicio, "La fecha de inicio es obligatoria");
        Objects.requireNonNull(fin, "La fecha de fin es obligatoria");
        if (!fin.isAfter(inicio)) {
            throw new IllegalArgumentException("La fecha de fin debe ser posterior al inicio");
        }
    }

    public static PeriodoVigencia desde(LocalDate inicio, int meses) {
        return new PeriodoVigencia(inicio, inicio.plusMonths(meses));
    }

    public boolean cubre(LocalDate fecha) {
        return !fecha.isBefore(inicio) && !fecha.isAfter(fin);
    }

    public boolean estaVencidoA(LocalDate fecha) {
        return fecha.isAfter(fin);
    }

    public long diasRestantes(LocalDate fecha) {
        return Math.max(0, ChronoUnit.DAYS.between(fecha, fin));
    }

    public int mesesDeDuracion() {
        return (int) ChronoUnit.MONTHS.between(inicio, fin);
    }

    public PeriodoVigencia renovarPor(int meses) {
        return new PeriodoVigencia(fin, fin.plusMonths(meses));
    }
}
