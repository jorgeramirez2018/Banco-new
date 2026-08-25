package com.banconew.polizas.application.dto;

import com.banconew.polizas.domain.model.EstadoPago;
import com.banconew.polizas.domain.model.PagoPrima;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PagoResponse(UUID id,
                           UUID polizaId,
                           int numeroCuota,
                           BigDecimal monto,
                           LocalDate fechaVencimiento,
                           EstadoPago estado,
                           String referenciaDebito,
                           String motivoRechazo) {

    public static PagoResponse desde(PagoPrima pago) {
        return new PagoResponse(pago.id(), pago.polizaId(), pago.numeroCuota(), pago.monto().valor(),
                pago.fechaVencimiento(), pago.estado(), pago.referenciaDebito(), pago.motivoRechazo());
    }
}
