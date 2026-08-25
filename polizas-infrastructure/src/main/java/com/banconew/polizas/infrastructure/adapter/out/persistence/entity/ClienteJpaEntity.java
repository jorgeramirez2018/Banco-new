package com.banconew.polizas.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "clientes", uniqueConstraints = @UniqueConstraint(
        name = "uk_cliente_documento", columnNames = {"tipo_documento", "numero_documento"}))
public class ClienteJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "tipo_documento", nullable = false, length = 30)
    private String tipoDocumento;

    @Column(name = "numero_documento", nullable = false, length = 20)
    private String numeroDocumento;

    @Column(name = "nombre_completo", nullable = false, length = 150)
    private String nombreCompleto;

    @Column(name = "correo", nullable = false, length = 150)
    private String correo;

    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @Column(name = "cuenta_bancaria", nullable = false, length = 20)
    private String cuentaBancaria;

    @Column(name = "segmento", nullable = false, length = 20)
    private String segmento;

    protected ClienteJpaEntity() {
    }

    public ClienteJpaEntity(UUID id, String tipoDocumento, String numeroDocumento, String nombreCompleto,
                            String correo, LocalDate fechaNacimiento, String cuentaBancaria, String segmento) {
        this.id = id;
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.fechaNacimiento = fechaNacimiento;
        this.cuentaBancaria = cuentaBancaria;
        this.segmento = segmento;
    }

    public UUID getId() {
        return id;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getCorreo() {
        return correo;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public String getCuentaBancaria() {
        return cuentaBancaria;
    }

    public String getSegmento() {
        return segmento;
    }
}
