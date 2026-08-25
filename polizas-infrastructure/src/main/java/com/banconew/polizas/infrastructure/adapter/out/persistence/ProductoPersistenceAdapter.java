package com.banconew.polizas.infrastructure.adapter.out.persistence;

import com.banconew.polizas.application.port.out.ProductoSeguroRepositoryPort;
import com.banconew.polizas.domain.model.ProductoSeguro;
import com.banconew.polizas.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.banconew.polizas.infrastructure.adapter.out.persistence.repository.ProductoSeguroJpaRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de catalogo con patron Cache-Aside: el catalogo cambia poco y se consulta
 * en cada cotizacion, por lo que se sirve desde cache y solo se va a la base ante un fallo de cache.
 */
@Component
public class ProductoPersistenceAdapter implements ProductoSeguroRepositoryPort {

    private final ProductoSeguroJpaRepository repositorio;

    public ProductoPersistenceAdapter(ProductoSeguroJpaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Cacheable(cacheNames = "productos", key = "'id:' + #id")
    public Optional<ProductoSeguro> buscarPorId(UUID id) {
        return repositorio.findById(id).map(PersistenceMapper::aDominio);
    }

    @Override
    @Cacheable(cacheNames = "productos", key = "'codigo:' + #codigo")
    public Optional<ProductoSeguro> buscarPorCodigo(String codigo) {
        return repositorio.findByCodigo(codigo).map(PersistenceMapper::aDominio);
    }

    @Override
    @Cacheable(cacheNames = "productos", key = "'activos'")
    public List<ProductoSeguro> listarActivos() {
        return repositorio.findByActivoTrue().stream().map(PersistenceMapper::aDominio).toList();
    }
}
