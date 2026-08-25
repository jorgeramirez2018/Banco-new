package com.banconew.polizas.domain.model.vo;

import java.util.Objects;
import java.util.regex.Pattern;

/** Documento de identidad del cliente. */
public record Documento(TipoDocumento tipo, String numero) {

    private static final Pattern FORMATO = Pattern.compile("^[A-Za-z0-9-]{5,20}$");

    public Documento {
        Objects.requireNonNull(tipo, "El tipo de documento es obligatorio");
        Objects.requireNonNull(numero, "El numero de documento es obligatorio");
        String limpio = numero.trim();
        if (!FORMATO.matcher(limpio).matches()) {
            throw new IllegalArgumentException("Numero de documento invalido: " + numero);
        }
        numero = limpio;
    }

    @Override
    public String toString() {
        return tipo + "-" + numero;
    }
}
