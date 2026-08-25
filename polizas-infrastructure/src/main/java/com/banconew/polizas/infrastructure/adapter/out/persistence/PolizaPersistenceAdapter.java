package com.banconew.polizas.infrastructure.adapter.out.persistence;

import com.banconew.polizas.application.port.out.PolizaRepositoryPort;
import com.banconew.polizas.domain.model.Poliza;
import com.banconew.polizas.infrastructure.adapter.out.persistence.entity.PolizaJpaEntity;
import com.banconew.polizas.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.banconew.polizas.infrastructure.adapter.out.persistence.repository.PolizaJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Adaptador de salida del agregado Poliza. Conserva la version para el bloqueo optimista. */
@Component
public class PolizaPersistenceAdapter implements PolizaRepositoryPort {

    private final PolizaJpaRepository repositorio;

    public PolizaPersistenceAdapter(PolizaJpaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Poliza guardar(Poliza poliza) {
        PolizaJpaEntity entidad = PersistenceMapper.aEntidad(poliza);
        repositorio.findById(poliza.id()).ifPresent(existente -> entidad.setVersion(existente.getVersion()));
        return PersistenceMapper.aDominio(repositorio.save(entidad));
    }

    @Override
    public Optional<Poliza> buscarPorId(UUID id) {
        return repositorio.findById(id).map(PersistenceMapper::aDominio);
    }

    @Override
    public Optional<Poliza> buscarPorNumero(String numeroPoliza) {
        return repositorio.findByNumeroPoliza(numeroPoliza).map(PersistenceMapper::aDominio);
    }

    @Override
    public List<Poliza> buscarPorCliente(UUID clienteId) {
        return repositorio.findByClienteId(clienteId).stream().map(PersistenceMapper::aDominio).toList();
    }

    @Override
    public long siguienteConsecutivo(int anio) {
        return repositorio.countByNumeroPolizaStartingWith("POL-" + anio + "-") + 1;
    }
}
