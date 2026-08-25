package com.banconew.polizas.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ReportarSiniestroCommand(UUID polizaId,
                                       LocalDate fechaOcurrencia,
                                       String descripcion,
                                       BigDecimal montoReclamado) {
}
