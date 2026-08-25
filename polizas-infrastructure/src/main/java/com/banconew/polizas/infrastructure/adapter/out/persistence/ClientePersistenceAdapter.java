package com.banconew.polizas.infrastructure.adapter.out.persistence;

import com.banconew.polizas.application.port.out.ClienteRepositoryPort;
import com.banconew.polizas.domain.model.Cliente;
import com.banconew.polizas.domain.model.vo.Documento;
import com.banconew.polizas.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import com.banconew.polizas.infrastructure.adapter.out.persistence.repository.ClienteJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/** Adaptador de salida que implementa el puerto de clientes sobre JPA. */
@Component
public class ClientePersistenceAdapter implements ClienteRepositoryPort {

    private final ClienteJpaRepository repositorio;

    public ClientePersistenceAdapter(ClienteJpaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Cliente guardar(Cliente cliente) {
        return PersistenceMapper.aDominio(repositorio.save(PersistenceMapper.aEntidad(cliente)));
    }

    @Override
    public Optional<Cliente> buscarPorId(UUID id) {
        return repositorio.findById(id).map(PersistenceMapper::aDominio);
    }

    @Override
    public Optional<Cliente> buscarPorDocumento(Documento documento) {
        return repositorio.findByTipoDocumentoAndNumeroDocumento(documento.tipo().name(), documento.numero())
                .map(PersistenceMapper::aDominio);
    }
}
