package com.banconew.polizas.infrastructure.adapter.out.persistence;

import com.banconew.polizas.application.port.out.SiniestroRepositoryPort;
import com.banconew.polizas.domain.model.Siniestro;
import com.banconew.polizas.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.banconew.polizas.infrastructure.adapter.out.persistence.repository.SiniestroJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class SiniestroPersistenceAdapter implements SiniestroRepositoryPort {

    private final SiniestroJpaRepository repositorio;

    public SiniestroPersistenceAdapter(SiniestroJpaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Siniestro guardar(Siniestro siniestro) {
        return PersistenceMapper.aDominio(repositorio.save(PersistenceMapper.aEntidad(siniestro)));
    }

    @Override
    public Optional<Siniestro> buscarPorId(UUID id) {
        return repositorio.findById(id).map(PersistenceMapper::aDominio);
    }

    @Override
    public List<Siniestro> buscarPorPoliza(UUID polizaId) {
        return repositorio.findByPolizaId(polizaId).stream().map(PersistenceMapper::aDominio).toList();
    }

    @Override
    public long siguienteConsecutivoCaso(int anio) {
        return repositorio.countByNumeroCasoStartingWith(String.format("SIN-%04d-", anio)) + 1;
    }
}
