package com.banconew.polizas.application.port.out;

import com.banconew.polizas.domain.model.Siniestro;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SiniestroRepositoryPort {

    Siniestro guardar(Siniestro siniestro);

    Optional<Siniestro> buscarPorId(UUID id);

    List<Siniestro> buscarPorPoliza(UUID polizaId);

    long siguienteConsecutivoCaso(int anio);
}
