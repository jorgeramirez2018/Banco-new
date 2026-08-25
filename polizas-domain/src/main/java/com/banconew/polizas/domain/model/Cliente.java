package com.banconew.polizas.domain.model;

import com.banconew.polizas.domain.exception.ReglaNegocioException;
import com.banconew.polizas.domain.model.vo.Documento;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;
import java.util.UUID;

/**
 * Agregado que representa al tomador de la poliza.
 * Un cliente de BancoNew siempre tiene una cuenta asociada para el debito de la prima.
 */
public class Cliente {

    private static final int EDAD_MINIMA = 18;

    private final UUID id;
    private final Documento documento;
    private final String nombreCompleto;
    private final String correo;
    private final LocalDate fechaNacimiento;
    private final String cuentaBancaria;
    private SegmentoCliente segmento;

    public Cliente(UUID id, Documento documento, String nombreCompleto, String correo,
                   LocalDate fechaNacimiento, String cuentaBancaria, SegmentoCliente segmento) {
        this.id = Objects.requireNonNull(id, "El identificador del cliente es obligatorio");
        this.documento = Objects.requireNonNull(documento, "El documento es obligatorio");
        this.nombreCompleto = validarNombre(nombreCompleto);
        this.correo = validarCorreo(correo);
        this.fechaNacimiento = Objects.requireNonNull(fechaNacimiento, "La fecha de nacimiento es obligatoria");
        this.cuentaBancaria = validarCuenta(cuentaBancaria);
        this.segmento = Objects.requireNonNull(segmento, "El segmento es obligatorio");
        validarMayoriaDeEdad();
    }

    public static Cliente registrar(Documento documento, String nombreCompleto, String correo,
                                    LocalDate fechaNacimiento, String cuentaBancaria, SegmentoCliente segmento) {
        return new Cliente(UUID.randomUUID(), documento, nombreCompleto, correo,
                fechaNacimiento, cuentaBancaria, segmento);
    }

    public int edad() {
        return edadA(LocalDate.now());
    }

    public int edadA(LocalDate fecha) {
        return Period.between(fechaNacimiento, fecha).getYears();
    }

    public void reclasificarEn(SegmentoCliente nuevoSegmento) {
        this.segmento = Objects.requireNonNull(nuevoSegmento, "El segmento es obligatorio");
    }

    private void validarMayoriaDeEdad() {
        if (edad() < EDAD_MINIMA) {
            throw new ReglaNegocioException("El tomador debe ser mayor de " + EDAD_MINIMA + " anios");
        }
    }

    private static String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaNegocioException("El nombre del cliente es obligatorio");
        }
        return nombre.trim();
    }

    private static String validarCorreo(String correo) {
        if (correo == null || !correo.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.-]{2,}$")) {
            throw new ReglaNegocioException("Correo electronico invalido: " + correo);
        }
        return correo.toLowerCase();
    }

    private static String validarCuenta(String cuenta) {
        if (cuenta == null || !cuenta.matches("^\\d{10,20}$")) {
            throw new ReglaNegocioException("Cuenta bancaria invalida: " + cuenta);
        }
        return cuenta;
    }

    public UUID id() {
        return id;
    }

    public Documento documento() {
        return documento;
    }

    public String nombreCompleto() {
        return nombreCompleto;
    }

    public String correo() {
        return correo;
    }

    public LocalDate fechaNacimiento() {
        return fechaNacimiento;
    }

    public String cuentaBancaria() {
        return cuentaBancaria;
    }

    public SegmentoCliente segmento() {
        return segmento;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Cliente otro && id.equals(otro.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
