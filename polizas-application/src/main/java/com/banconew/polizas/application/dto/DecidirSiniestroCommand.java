package com.banconew.polizas.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record DecidirSiniestroCommand(UUID siniestroId,
                                      boolean aprobado,
                                      BigDecimal montoAprobado,
                                      String sustento) {
}
