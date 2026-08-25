package com.banconew.polizas.infrastructure.adapter.out.persistence.repository;

import com.banconew.polizas.infrastructure.adapter.out.persistence.entity.SiniestroJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SiniestroJpaRepository extends JpaRepository<SiniestroJpaEntity, UUID> {

    List<SiniestroJpaEntity> findByPolizaId(UUID polizaId);

    long countByNumeroCasoStartingWith(String prefijo);
}
