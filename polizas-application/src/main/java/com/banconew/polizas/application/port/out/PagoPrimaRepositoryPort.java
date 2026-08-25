package com.banconew.polizas.application.port.out;

import com.banconew.polizas.domain.model.PagoPrima;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PagoPrimaRepositoryPort {

    PagoPrima guardar(PagoPrima pago);

    List<PagoPrima> guardarTodos(List<PagoPrima> pagos);

    Optional<PagoPrima> buscarPorId(UUID id);

    List<PagoPrima> buscarPorPoliza(UUID polizaId);

    Optional<PagoPrima> buscarPorPolizaYCuota(UUID polizaId, int numeroCuota);

    /** Soporta el patron de idempotencia ante reintentos del canal. */
    Optional<PagoPrima> buscarPorClaveIdempotencia(String claveIdempotencia);

    Optional<PagoPrima> buscarPrimeraCuotaPendiente(UUID polizaId);
}
