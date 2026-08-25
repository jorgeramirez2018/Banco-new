package com.banconew.polizas.application.dto;

import com.banconew.polizas.domain.model.EstadoPoliza;
import com.banconew.polizas.domain.model.FormaPago;
import com.banconew.polizas.domain.model.Periodicidad;
import com.banconew.polizas.domain.model.Poliza;
import com.banconew.polizas.domain.model.RamoSeguro;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PolizaResponse(UUID id,
                             String numeroPoliza,
                             UUID clienteId,
                             UUID productoId,
                             RamoSeguro ramo,
                             BigDecimal sumaAsegurada,
                             BigDecimal primaAnual,
                             BigDecimal valorCuota,
                             String moneda,
                             LocalDate inicioVigencia,
                             LocalDate finVigencia,
                             EstadoPoliza estado,
                             FormaPago formaPago,
                             Periodicidad periodicidad,
                             List<CoberturaResponse> coberturas) {

    public static PolizaResponse desde(Poliza poliza) {
        return new PolizaResponse(poliza.id(), poliza.numero().valor(), poliza.clienteId(), poliza.productoId(),
                poliza.ramo(), poliza.sumaAsegurada().valor(), poliza.primaAnual().valor(),
                poliza.valorCuota().valor(), poliza.primaAnual().moneda().name(),
                poliza.vigencia().inicio(), poliza.vigencia().fin(), poliza.estado(), poliza.formaPago(),
                poliza.periodicidad(), poliza.coberturas().stream().map(CoberturaResponse::desde).toList());
    }
}
