package com.banconew.polizas.domain.model.vo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Objeto de valor que representa un importe monetario.
 * Es inmutable y no permite operar entre monedas distintas.
 */
public record Dinero(BigDecimal valor, Moneda moneda) {

    private static final int ESCALA = 2;

    public Dinero {
        Objects.requireNonNull(valor, "El valor monetario es obligatorio");
        Objects.requireNonNull(moneda, "La moneda es obligatoria");
        if (valor.signum() < 0) {
            throw new IllegalArgumentException("El valor monetario no puede ser negativo: " + valor);
        }
        valor = valor.setScale(ESCALA, RoundingMode.HALF_UP);
    }

    public static Dinero de(BigDecimal valor, Moneda moneda) {
        return new Dinero(valor, moneda);
    }

    public static Dinero cop(double valor) {
        return new Dinero(BigDecimal.valueOf(valor), Moneda.COP);
    }

    public static Dinero cero(Moneda moneda) {
        return new Dinero(BigDecimal.ZERO, moneda);
    }

    public Dinero sumar(Dinero otro) {
        validarMoneda(otro);
        return new Dinero(this.valor.add(otro.valor), moneda);
    }

    public Dinero restar(Dinero otro) {
        validarMoneda(otro);
        return new Dinero(this.valor.subtract(otro.valor), moneda);
    }

    public Dinero multiplicar(BigDecimal factor) {
        return new Dinero(this.valor.multiply(factor), moneda);
    }

    public Dinero dividir(int divisor) {
        if (divisor <= 0) {
            throw new IllegalArgumentException("El divisor debe ser mayor que cero");
        }
        return new Dinero(this.valor.divide(BigDecimal.valueOf(divisor), ESCALA, RoundingMode.HALF_UP), moneda);
    }

    public boolean esMayorQue(Dinero otro) {
        validarMoneda(otro);
        return this.valor.compareTo(otro.valor) > 0;
    }

    public boolean esMenorQue(Dinero otro) {
        validarMoneda(otro);
        return this.valor.compareTo(otro.valor) < 0;
    }

    private void validarMoneda(Dinero otro) {
        Objects.requireNonNull(otro, "El importe comparado es obligatorio");
        if (this.moneda != otro.moneda) {
            throw new IllegalArgumentException("No se pueden operar importes en monedas distintas: "
                    + this.moneda + " y " + otro.moneda);
        }
    }

    @Override
    public String toString() {
        return valor.toPlainString() + " " + moneda;
    }
}
