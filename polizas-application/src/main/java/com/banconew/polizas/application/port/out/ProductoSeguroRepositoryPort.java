package com.banconew.polizas.application.port.out;

import com.banconew.polizas.domain.model.ProductoSeguro;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductoSeguroRepositoryPort {

    Optional<ProductoSeguro> buscarPorId(UUID id);

    Optional<ProductoSeguro> buscarPorCodigo(String codigo);

    List<ProductoSeguro> listarActivos();
}
