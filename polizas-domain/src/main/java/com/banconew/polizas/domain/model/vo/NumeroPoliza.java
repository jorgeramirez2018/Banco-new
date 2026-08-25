package com.banconew.polizas.domain.model.vo;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Identificador de negocio de la poliza con formato POL-AAAA-NNNNNNN.
 * Es el numero que ve el cliente en su certificado.
 */
public record NumeroPoliza(String valor) {

    private static final Pattern FORMATO = Pattern.compile("^POL-\\d{4}-\\d{7}$");

    public NumeroPoliza {
        Objects.requireNonNull(valor, "El numero de poliza es obligatorio");
        if (!FORMATO.matcher(valor).matches()) {
            throw new IllegalArgumentException("Numero de poliza invalido: " + valor
                    + ". Formato esperado POL-AAAA-NNNNNNN");
        }
    }

    public static NumeroPoliza generar(int anio, long consecutivo) {
        if (consecutivo <= 0 || consecutivo > 9_999_999L) {
            throw new IllegalArgumentException("Consecutivo fuera de rango: " + consecutivo);
        }
        return new NumeroPoliza(String.format("POL-%04d-%07d", anio, consecutivo));
    }

    @Override
    public String toString() {
        return valor;
    }
}
