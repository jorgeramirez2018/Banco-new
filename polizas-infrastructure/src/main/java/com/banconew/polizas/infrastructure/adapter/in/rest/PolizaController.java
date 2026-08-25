package com.banconew.polizas.infrastructure.adapter.in.rest;

import com.banconew.polizas.application.dto.DebitarPrimaCommand;
import com.banconew.polizas.application.dto.PagoResponse;
import com.banconew.polizas.application.dto.PolizaResponse;
import com.banconew.polizas.application.port.in.CancelarPolizaUseCase;
import com.banconew.polizas.application.port.in.ConsultarPagosUseCase;
import com.banconew.polizas.application.port.in.ConsultarPolizaUseCase;
import com.banconew.polizas.application.port.in.CotizarPolizaUseCase;
import com.banconew.polizas.application.port.in.DebitarPrimaUseCase;
import com.banconew.polizas.application.port.in.EmitirPolizaUseCase;
import com.banconew.polizas.application.port.in.RenovarPolizaUseCase;
import com.banconew.polizas.infrastructure.adapter.in.rest.dto.CancelarPolizaRequest;
import com.banconew.polizas.infrastructure.adapter.in.rest.dto.CotizarPolizaRequest;
import com.banconew.polizas.infrastructure.adapter.in.rest.dto.DebitarPrimaRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.UUID;

/** Adaptador de entrada REST del ciclo de vida de la poliza. */
@RestController
@RequestMapping("/api/v1/polizas")
@Tag(name = "Polizas", description = "Cotizacion, emision, cobro, cancelacion y renovacion")
public class PolizaController {

    private final CotizarPolizaUseCase cotizarPoliza;
    private final EmitirPolizaUseCase emitirPoliza;
    private final ConsultarPolizaUseCase consultarPoliza;
    private final CancelarPolizaUseCase cancelarPoliza;
    private final RenovarPolizaUseCase renovarPoliza;
    private final DebitarPrimaUseCase debitarPrima;
    private final ConsultarPagosUseCase consultarPagos;

    public PolizaController(CotizarPolizaUseCase cotizarPoliza, EmitirPolizaUseCase emitirPoliza,
                            ConsultarPolizaUseCase consultarPoliza, CancelarPolizaUseCase cancelarPoliza,
                            RenovarPolizaUseCase renovarPoliza, DebitarPrimaUseCase debitarPrima,
                            ConsultarPagosUseCase consultarPagos) {
        this.cotizarPoliza = cotizarPoliza;
        this.emitirPoliza = emitirPoliza;
        this.consultarPoliza = consultarPoliza;
        this.cancelarPoliza = cancelarPoliza;
        this.renovarPoliza = renovarPoliza;
        this.debitarPrima = debitarPrima;
        this.consultarPagos = consultarPagos;
    }

    @PostMapping("/cotizaciones")
    @Operation(summary = "Tarifica y crea la poliza en estado COTIZADA")
    public ResponseEntity<PolizaResponse> cotizar(@Valid @RequestBody CotizarPolizaRequest peticion,
                                                  UriComponentsBuilder uriBuilder) {
        PolizaResponse cotizada = cotizarPoliza.cotizar(peticion.aComando());
        return ResponseEntity
                .created(uriBuilder.path("/api/v1/polizas/{id}").build(cotizada.id()))
                .body(cotizada);
    }

    @PostMapping("/{polizaId}/emision")
    @Operation(summary = "Emite la poliza y genera su plan de cuotas")
    public PolizaResponse emitir(@PathVariable UUID polizaId) {
        return emitirPoliza.emitir(polizaId);
    }

    @GetMapping("/{polizaId}")
    @Operation(summary = "Consulta una poliza por identificador")
    public PolizaResponse porId(@PathVariable UUID polizaId) {
        return consultarPoliza.porId(polizaId);
    }

    @GetMapping
    @Operation(summary = "Consulta polizas por cliente o por numero")
    public List<PolizaResponse> buscar(@RequestParam(required = false) UUID clienteId,
                                       @RequestParam(required = false) String numero) {
        if (numero != null) {
            return List.of(consultarPoliza.porNumero(numero));
        }
        return consultarPoliza.porCliente(clienteId);
    }

    @PostMapping("/{polizaId}/cancelacion")
    @Operation(summary = "Cancela la poliza dejando trazabilidad del motivo")
    public PolizaResponse cancelar(@PathVariable UUID polizaId,
                                   @Valid @RequestBody CancelarPolizaRequest peticion) {
        return cancelarPoliza.cancelar(polizaId, peticion.motivo());
    }

    @PostMapping("/{polizaId}/renovacion")
    @Operation(summary = "Genera la poliza sucesora con la prima recalculada")
    public PolizaResponse renovar(@PathVariable UUID polizaId) {
        return renovarPoliza.renovar(polizaId);
    }

    @PostMapping("/{polizaId}/pagos")
    @Operation(summary = "Debita una cuota de prima contra el core bancario de forma idempotente")
    public PagoResponse debitar(@PathVariable UUID polizaId,
                                @RequestHeader(name = "Idempotency-Key") String claveIdempotencia,
                                @RequestBody(required = false) DebitarPrimaRequest peticion) {
        Integer numeroCuota = peticion == null ? null : peticion.numeroCuota();
        return debitarPrima.debitar(new DebitarPrimaCommand(polizaId, numeroCuota, claveIdempotencia));
    }

    @GetMapping("/{polizaId}/pagos")
    @Operation(summary = "Lista el plan de cuotas de la poliza")
    public List<PagoResponse> pagos(@PathVariable UUID polizaId) {
        return consultarPagos.porPoliza(polizaId);
    }
}
