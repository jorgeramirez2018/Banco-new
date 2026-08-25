package com.banconew.polizas.application.port.out;

import com.banconew.polizas.domain.model.Cliente;
import com.banconew.polizas.domain.model.vo.Documento;

import java.util.Optional;
import java.util.UUID;

/** Puerto de salida hacia el almacen de clientes. Lo implementa el adaptador JPA. */
public interface ClienteRepositoryPort {

    Cliente guardar(Cliente cliente);

    Optional<Cliente> buscarPorId(UUID id);

    Optional<Cliente> buscarPorDocumento(Documento documento);
}
