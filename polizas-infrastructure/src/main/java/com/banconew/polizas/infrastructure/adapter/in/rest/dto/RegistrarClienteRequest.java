package com.banconew.polizas.infrastructure.adapter.in.rest.dto;

import com.banconew.polizas.application.dto.RegistrarClienteCommand;
import com.banconew.polizas.domain.model.SegmentoCliente;
import com.banconew.polizas.domain.model.vo.TipoDocumento;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record RegistrarClienteRequest(
        @NotNull TipoDocumento tipoDocumento,
        @NotBlank String numeroDocumento,
        @NotBlank String nombreCompleto,
        @NotBlank @Email String correo,
        @NotNull @Past LocalDate fechaNacimiento,
        @NotBlank @Pattern(regexp = "^\\d{10,20}$", message = "La cuenta debe tener entre 10 y 20 digitos")
        String cuentaBancaria,
        SegmentoCliente segmento) {

    public RegistrarClienteCommand aComando() {
        return new RegistrarClienteCommand(tipoDocumento, numeroDocumento, nombreCompleto, correo,
                fechaNacimiento, cuentaBancaria, segmento == null ? SegmentoCliente.ESTANDAR : segmento);
    }
}
