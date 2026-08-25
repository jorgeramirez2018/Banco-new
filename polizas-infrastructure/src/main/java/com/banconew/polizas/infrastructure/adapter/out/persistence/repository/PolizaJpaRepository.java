package com.banconew.polizas.infrastructure.adapter.out.persistence.repository;

import com.banconew.polizas.infrastructure.adapter.out.persistence.entity.PolizaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PolizaJpaRepository extends JpaRepository<PolizaJpaEntity, UUID> {

    Optional<PolizaJpaEntity> findByNumeroPoliza(String numeroPoliza);

    List<PolizaJpaEntity> findByClienteId(UUID clienteId);

    long countByNumeroPolizaStartingWith(String prefijo);
}
