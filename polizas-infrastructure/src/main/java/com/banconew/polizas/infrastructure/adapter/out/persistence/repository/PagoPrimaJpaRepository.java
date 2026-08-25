package com.banconew.polizas.infrastructure.adapter.out.persistence.repository;

import com.banconew.polizas.infrastructure.adapter.out.persistence.entity.PagoPrimaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PagoPrimaJpaRepository extends JpaRepository<PagoPrimaJpaEntity, UUID> {

    List<PagoPrimaJpaEntity> findByPolizaIdOrderByNumeroCuotaAsc(UUID polizaId);

    Optional<PagoPrimaJpaEntity> findByPolizaIdAndNumeroCuota(UUID polizaId, int numeroCuota);

    Optional<PagoPrimaJpaEntity> findByClaveIdempotencia(String claveIdempotencia);

    Optional<PagoPrimaJpaEntity> findFirstByPolizaIdAndEstadoNotOrderByNumeroCuotaAsc(UUID polizaId, String estado);
}
