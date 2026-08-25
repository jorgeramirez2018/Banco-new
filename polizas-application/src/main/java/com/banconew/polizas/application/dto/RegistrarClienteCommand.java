package com.banconew.polizas.application.dto;

import com.banconew.polizas.domain.model.SegmentoCliente;
import com.banconew.polizas.domain.model.vo.TipoDocumento;

import java.time.LocalDate;

public record RegistrarClienteCommand(TipoDocumento tipoDocumento,
                                      String numeroDocumento,
                                      String nombreCompleto,
                                      String correo,
                                      LocalDate fechaNacimiento,
                                      String cuentaBancaria,
                                      SegmentoCliente segmento) {
}
