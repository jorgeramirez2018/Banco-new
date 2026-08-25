package com.banconew.polizas.infrastructure.adapter.in.rest;

import com.banconew.polizas.application.dto.SiniestroResponse;
import com.banconew.polizas.application.port.in.GestionarSiniestroUseCase;
import com.banconew.polizas.application.port.in.ReportarSiniestroUseCase;
import com.banconew.polizas.infrastructure.adapter.in.rest.dto.DecidirSiniestroRequest;
import com.banconew.polizas.infrastructure.adapter.in.rest.dto.ReportarSiniestroRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

/** Adaptador de entrada REST del proceso de siniestros. */
@RestController
@RequestMapping("/api/v1/siniestros")
@Tag(name = "Siniestros", description = "Aviso, analisis, decision y pago de la indemnizacion")
public class SiniestroController {

    private final ReportarSiniestroUseCase reportarSiniestro;
    private final GestionarSiniestroUseCase gestionarSiniestro;

    public SiniestroController(ReportarSiniestroUseCase reportarSiniestro,
                               GestionarSiniestroUseCase gestionarSiniestro) {
        this.reportarSiniestro = reportarSiniestro;
        this.gestionarSiniestro = gestionarSiniestro;
    }

    @PostMapping
    @Operation(summary = "Registra el aviso de siniestro validando la cobertura de la poliza")
    public ResponseEntity<SiniestroResponse> reportar(@Valid @RequestBody ReportarSiniestroRequest peticion,
                                                      UriComponentsBuilder uriBuilder) {
        SiniestroResponse creado = reportarSiniestro.reportar(peticion.aComando());
        return ResponseEntity
                .created(uriBuilder.path("/api/v1/siniestros/{id}").build(creado.id()))
                .body(creado);
    }

    @GetMapping("/{siniestroId}")
    @Operation(summary = "Consulta el estado del caso")
    public SiniestroResponse porId(@PathVariable UUID siniestroId) {
        return gestionarSiniestro.porId(siniestroId);
    }

    @PostMapping("/{siniestroId}/analisis")
    @Operation(summary = "Envia el caso al equipo de analisis tecnico")
    public SiniestroResponse analizar(@PathVariable UUID siniestroId) {
        return gestionarSiniestro.enviarAAnalisis(siniestroId);
    }

    @PostMapping("/{siniestroId}/decision")
    @Operation(summary = "Aprueba o rechaza la reclamacion")
    public SiniestroResponse decidir(@PathVariable UUID siniestroId,
                                     @Valid @RequestBody DecidirSiniestroRequest peticion) {
        return gestionarSiniestro.decidir(peticion.aComando(siniestroId));
    }

    @PostMapping("/{siniestroId}/pago")
    @Operation(summary = "Abona la indemnizacion en la cuenta del asegurado")
    public SiniestroResponse pagar(@PathVariable UUID siniestroId) {
        return gestionarSiniestro.pagarIndemnizacion(siniestroId);
    }
}
