package com.banconew.polizas.infrastructure.adapter.in.rest;

import com.banconew.polizas.application.dto.ClienteResponse;
import com.banconew.polizas.application.port.in.ConsultarClienteUseCase;
import com.banconew.polizas.application.port.in.RegistrarClienteUseCase;
import com.banconew.polizas.infrastructure.adapter.in.rest.dto.RegistrarClienteRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

/** Adaptador de entrada REST para el alta y consulta de clientes. */
@RestController
@RequestMapping("/api/v1/clientes")
@Tag(name = "Clientes", description = "Alta y consulta del tomador de la poliza")
public class ClienteController {

    private final RegistrarClienteUseCase registrarCliente;
    private final ConsultarClienteUseCase consultarCliente;

    public ClienteController(RegistrarClienteUseCase registrarCliente, ConsultarClienteUseCase consultarCliente) {
        this.registrarCliente = registrarCliente;
        this.consultarCliente = consultarCliente;
    }

    @PostMapping
    @Operation(summary = "Registra un cliente y valida su cuenta contra el core bancario")
    public ResponseEntity<ClienteResponse> registrar(@Valid @RequestBody RegistrarClienteRequest peticion,
                                                     UriComponentsBuilder uriBuilder) {
        ClienteResponse creado = registrarCliente.registrar(peticion.aComando());
        return ResponseEntity
                .created(uriBuilder.path("/api/v1/clientes/{id}").build(creado.id()))
                .body(creado);
    }

    @GetMapping("/{clienteId}")
    @Operation(summary = "Consulta un cliente por su identificador")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.OK)
    public ClienteResponse porId(@PathVariable UUID clienteId) {
        return consultarCliente.porId(clienteId);
    }
}
