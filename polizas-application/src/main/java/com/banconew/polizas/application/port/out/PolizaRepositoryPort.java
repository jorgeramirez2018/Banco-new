package com.banconew.polizas.application.port.out;

import com.banconew.polizas.domain.model.Poliza;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PolizaRepositoryPort {

    Poliza guardar(Poliza poliza);

    Optional<Poliza> buscarPorId(UUID id);

    Optional<Poliza> buscarPorNumero(String numeroPoliza);

    List<Poliza> buscarPorCliente(UUID clienteId);

    /** Consecutivo anual usado para construir el numero de poliza. */
    long siguienteConsecutivo(int anio);
}
