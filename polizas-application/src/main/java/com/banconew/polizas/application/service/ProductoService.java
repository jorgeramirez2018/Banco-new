package com.banconew.polizas.application.service;

import com.banconew.polizas.application.dto.ProductoResponse;
import com.banconew.polizas.application.port.in.ConsultarProductosUseCase;
import com.banconew.polizas.application.port.out.ProductoSeguroRepositoryPort;

import java.util.List;

/** Caso de uso de consulta del catalogo comercial. */
public class ProductoService implements ConsultarProductosUseCase {

    private final ProductoSeguroRepositoryPort productoRepository;

    public ProductoService(ProductoSeguroRepositoryPort productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    public List<ProductoResponse> listarActivos() {
        return productoRepository.listarActivos().stream()
                .map(ProductoResponse::desde)
                .toList();
    }
}
