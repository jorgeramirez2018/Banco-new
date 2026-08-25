package com.banconew.polizas.application.service;

import com.banconew.polizas.application.dto.ClienteResponse;
import com.banconew.polizas.application.dto.RegistrarClienteCommand;
import com.banconew.polizas.application.port.in.ConsultarClienteUseCase;
import com.banconew.polizas.application.port.in.RegistrarClienteUseCase;
import com.banconew.polizas.application.port.out.ClienteRepositoryPort;
import com.banconew.polizas.application.port.out.CoreBancarioPort;
import com.banconew.polizas.domain.exception.RecursoNoEncontradoException;
import com.banconew.polizas.domain.exception.ReglaNegocioException;
import com.banconew.polizas.domain.model.Cliente;
import com.banconew.polizas.domain.model.vo.Documento;

import java.util.UUID;

/**
 * Caso de uso de gestion de clientes. Antes de dar de alta al tomador verifica
 * contra el core bancario que la cuenta declarada exista y este activa.
 */
public class ClienteService implements RegistrarClienteUseCase, ConsultarClienteUseCase {

    private final ClienteRepositoryPort clienteRepository;
    private final CoreBancarioPort coreBancario;

    public ClienteService(ClienteRepositoryPort clienteRepository, CoreBancarioPort coreBancario) {
        this.clienteRepository = clienteRepository;
        this.coreBancario = coreBancario;
    }

    @Override
    public ClienteResponse registrar(RegistrarClienteCommand comando) {
        Documento documento = new Documento(comando.tipoDocumento(), comando.numeroDocumento());
        clienteRepository.buscarPorDocumento(documento).ifPresent(existente -> {
            throw new ReglaNegocioException("Ya existe un cliente registrado con el documento " + documento);
        });

        CoreBancarioPort.CuentaBancaria cuenta = coreBancario.consultarCuenta(comando.cuentaBancaria());
        if (!cuenta.activa()) {
            throw new ReglaNegocioException("La cuenta " + comando.cuentaBancaria() + " no esta activa en el core bancario");
        }

        Cliente cliente = Cliente.registrar(documento, comando.nombreCompleto(), comando.correo(),
                comando.fechaNacimiento(), comando.cuentaBancaria(), comando.segmento());
        return ClienteResponse.desde(clienteRepository.guardar(cliente));
    }

    @Override
    public ClienteResponse porId(UUID clienteId) {
        return clienteRepository.buscarPorId(clienteId)
                .map(ClienteResponse::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente", clienteId));
    }
}
