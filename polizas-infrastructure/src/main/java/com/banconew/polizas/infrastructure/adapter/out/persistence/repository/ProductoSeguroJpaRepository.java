package com.banconew.polizas.infrastructure.adapter.out.persistence.repository;

import com.banconew.polizas.infrastructure.adapter.out.persistence.entity.ProductoSeguroJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductoSeguroJpaRepository extends JpaRepository<ProductoSeguroJpaEntity, UUID> {

    Optional<ProductoSeguroJpaEntity> findByCodigo(String codigo);

    List<ProductoSeguroJpaEntity> findByActivoTrue();
}
