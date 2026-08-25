package com.banconew.polizas.application.dto;

import java.util.UUID;

/**
 * La clave de idempotencia la envia el canal en la cabecera Idempotency-Key
 * y garantiza que un reintento no genere un segundo debito.
 */
public record DebitarPrimaCommand(UUID polizaId, Integer numeroCuota, String claveIdempotencia) {
}
