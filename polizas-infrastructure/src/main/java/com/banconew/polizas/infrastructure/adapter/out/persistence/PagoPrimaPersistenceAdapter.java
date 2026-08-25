package com.banconew.polizas.infrastructure.adapter.out.persistence;

import com.banconew.polizas.application.port.out.PagoPrimaRepositoryPort;
import com.banconew.polizas.domain.model.EstadoPago;
import com.banconew.polizas.domain.model.PagoPrima;
import com.banconew.polizas.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.banconew.polizas.infrastructure.adapter.out.persistence.repository.PagoPrimaJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class PagoPrimaPersistenceAdapter implements PagoPrimaRepositoryPort {

    private final PagoPrimaJpaRepository repositorio;

    public PagoPrimaPersistenceAdapter(PagoPrimaJpaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public PagoPrima guardar(PagoPrima pago) {
        return PersistenceMapper.aDominio(repositorio.save(PersistenceMapper.aEntidad(pago)));
    }

    @Override
    public List<PagoPrima> guardarTodos(List<PagoPrima> pagos) {
        return repositorio.saveAll(pagos.stream().map(PersistenceMapper::aEntidad).toList())
                .stream().map(PersistenceMapper::aDominio).toList();
    }

    @Override
    public Optional<PagoPrima> buscarPorId(UUID id) {
        return repositorio.findById(id).map(PersistenceMapper::aDominio);
    }

    @Override
    public List<PagoPrima> buscarPorPoliza(UUID polizaId) {
        return repositorio.findByPolizaIdOrderByNumeroCuotaAsc(polizaId).stream()
                .map(PersistenceMapper::aDominio).toList();
    }

    @Override
    public Optional<PagoPrima> buscarPorPolizaYCuota(UUID polizaId, int numeroCuota) {
        return repositorio.findByPolizaIdAndNumeroCuota(polizaId, numeroCuota).map(PersistenceMapper::aDominio);
    }

    @Override
    public Optional<PagoPrima> buscarPorClaveIdempotencia(String claveIdempotencia) {
        if (claveIdempotencia == null || claveIdempotencia.isBlank()) {
            return Optional.empty();
        }
        return repositorio.findByClaveIdempotencia(claveIdempotencia).map(PersistenceMapper::aDominio);
    }

    @Override
    public Optional<PagoPrima> buscarPrimeraCuotaPendiente(UUID polizaId) {
        return repositorio.findFirstByPolizaIdAndEstadoNotOrderByNumeroCuotaAsc(polizaId, EstadoPago.APLICADO.name())
                .map(PersistenceMapper::aDominio);
    }
}
