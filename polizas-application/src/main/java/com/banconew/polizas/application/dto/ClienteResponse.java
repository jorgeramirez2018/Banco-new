package com.banconew.polizas.application.dto;

import com.banconew.polizas.domain.model.Cliente;
import com.banconew.polizas.domain.model.SegmentoCliente;

import java.time.LocalDate;
import java.util.UUID;

public record ClienteResponse(UUID id,
                              String documento,
                              String nombreCompleto,
                              String correo,
                              LocalDate fechaNacimiento,
                              String cuentaBancaria,
                              SegmentoCliente segmento) {

    public static ClienteResponse desde(Cliente cliente) {
        return new ClienteResponse(cliente.id(), cliente.documento().toString(), cliente.nombreCompleto(),
                cliente.correo(), cliente.fechaNacimiento(), enmascarar(cliente.cuentaBancaria()), cliente.segmento());
    }

    private static String enmascarar(String cuenta) {
        if (cuenta == null || cuenta.length() <= 4) {
            return "****";
        }
        return "****" + cuenta.substring(cuenta.length() - 4);
    }
}
