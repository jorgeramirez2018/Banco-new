package com.banconew.polizas.domain.model;

import com.banconew.polizas.domain.exception.EstadoInvalidoException;
import com.banconew.polizas.domain.exception.ReglaNegocioException;
import com.banconew.polizas.domain.model.vo.Cobertura;
import com.banconew.polizas.domain.model.vo.Dinero;
import com.banconew.polizas.domain.model.vo.NumeroPoliza;
import com.banconew.polizas.domain.model.vo.PeriodoVigencia;

import java.time.Instant;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Raiz del agregado Poliza. Concentra las reglas de negocio del contrato de seguro:
 * transiciones de estado, vigencia, cobertura y renovacion.
 * Las entidades relacionadas (siniestros y pagos) se referencian por identificador
 * para mantener el agregado pequenio y consistente en una sola transaccion.
 */
public class Poliza {

    private static final Set<EstadoPoliza> ESTADOS_CANCELABLES =
            EnumSet.of(EstadoPoliza.COTIZADA, EstadoPoliza.VIGENTE, EstadoPoliza.SUSPENDIDA);

    private final UUID id;
    private final NumeroPoliza numero;
    private final UUID clienteId;
    private final UUID productoId;
    private final RamoSeguro ramo;
    private final Dinero sumaAsegurada;
    private final Dinero primaAnual;
    private final List<Cobertura> coberturas;
    private final FormaPago formaPago;
    private final Periodicidad periodicidad;
    private final String cuentaDebito;
    private final Instant creadaEn;

    private PeriodoVigencia vigencia;
    private EstadoPoliza estado;
    private String motivoCancelacion;

    public Poliza(UUID id, NumeroPoliza numero, UUID clienteId, UUID productoId, RamoSeguro ramo,
                  Dinero sumaAsegurada, Dinero primaAnual, List<Cobertura> coberturas,
                  PeriodoVigencia vigencia, EstadoPoliza estado, FormaPago formaPago,
                  Periodicidad periodicidad, String cuentaDebito, Instant creadaEn) {
        this.id = Objects.requireNonNull(id, "El identificador de la poliza es obligatorio");
        this.numero = Objects.requireNonNull(numero, "El numero de poliza es obligatorio");
        this.clienteId = Objects.requireNonNull(clienteId, "El cliente es obligatorio");
        this.productoId = Objects.requireNonNull(productoId, "El producto es obligatorio");
        this.ramo = Objects.requireNonNull(ramo, "El ramo es obligatorio");
        this.sumaAsegurada = Objects.requireNonNull(sumaAsegurada, "La suma asegurada es obligatoria");
        this.primaAnual = Objects.requireNonNull(primaAnual, "La prima es obligatoria");
        this.coberturas = List.copyOf(Objects.requireNonNull(coberturas, "Las coberturas son obligatorias"));
        this.vigencia = Objects.requireNonNull(vigencia, "La vigencia es obligatoria");
        this.estado = Objects.requireNonNull(estado, "El estado es obligatorio");
        this.formaPago = Objects.requireNonNull(formaPago, "La forma de pago es obligatoria");
        this.periodicidad = Objects.requireNonNull(periodicidad, "La periodicidad es obligatoria");
        this.cuentaDebito = cuentaDebito;
        this.creadaEn = Objects.requireNonNull(creadaEn, "La fecha de creacion es obligatoria");
        if (coberturas.isEmpty()) {
            throw new ReglaNegocioException("La poliza debe tener al menos una cobertura");
        }
        if (formaPago == FormaPago.DEBITO_AUTOMATICO && (cuentaDebito == null || cuentaDebito.isBlank())) {
            throw new ReglaNegocioException("El debito automatico exige una cuenta de cargo");
        }
    }

    /** Pasa la poliza de cotizacion a contrato vigente. */
    public void emitir(LocalDate fechaEmision) {
        if (estado != EstadoPoliza.COTIZADA) {
            throw new EstadoInvalidoException("Solo se puede emitir una poliza en estado COTIZADA. Estado actual: " + estado);
        }
        if (vigencia.estaVencidoA(fechaEmision)) {
            throw new ReglaNegocioException("La cotizacion vencio el " + vigencia.fin() + " y debe recalcularse");
        }
        this.estado = EstadoPoliza.VIGENTE;
    }

    /** Suspende la cobertura por mora en el pago de la prima. */
    public void suspenderPorMora() {
        if (estado != EstadoPoliza.VIGENTE) {
            throw new EstadoInvalidoException("Solo una poliza VIGENTE puede suspenderse. Estado actual: " + estado);
        }
        this.estado = EstadoPoliza.SUSPENDIDA;
    }

    /** Rehabilita la cobertura una vez normalizada la cartera. */
    public void rehabilitar() {
        if (estado != EstadoPoliza.SUSPENDIDA) {
            throw new EstadoInvalidoException("Solo una poliza SUSPENDIDA puede rehabilitarse. Estado actual: " + estado);
        }
        this.estado = EstadoPoliza.VIGENTE;
    }

    public void cancelar(String motivo) {
        if (!ESTADOS_CANCELABLES.contains(estado)) {
            throw new EstadoInvalidoException("No se puede cancelar una poliza en estado " + estado);
        }
        if (motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("La cancelacion exige un motivo");
        }
        this.estado = EstadoPoliza.CANCELADA;
        this.motivoCancelacion = motivo;
    }

    public void vencer(LocalDate fecha) {
        if (estado != EstadoPoliza.VIGENTE && estado != EstadoPoliza.SUSPENDIDA) {
            throw new EstadoInvalidoException("No se puede vencer una poliza en estado " + estado);
        }
        if (!vigencia.estaVencidoA(fecha)) {
            throw new ReglaNegocioException("La poliza aun esta dentro de su vigencia hasta " + vigencia.fin());
        }
        this.estado = EstadoPoliza.VENCIDA;
    }

    /**
     * Genera la poliza sucesora y marca la actual como renovada.
     * La sucesora arranca el dia en que termina la vigencia vigente.
     */
    public Poliza renovar(NumeroPoliza numeroNuevo, Dinero primaRenovacion, int mesesVigencia, LocalDate fecha) {
        if (estado != EstadoPoliza.VIGENTE && estado != EstadoPoliza.VENCIDA) {
            throw new EstadoInvalidoException("Solo se renueva una poliza VIGENTE o VENCIDA. Estado actual: " + estado);
        }
        if (fecha.isBefore(vigencia.fin().minusDays(45))) {
            throw new ReglaNegocioException("La renovacion se habilita 45 dias antes del vencimiento");
        }
        Poliza sucesora = new Poliza(UUID.randomUUID(), numeroNuevo, clienteId, productoId, ramo,
                sumaAsegurada, primaRenovacion, coberturas, vigencia.renovarPor(mesesVigencia),
                EstadoPoliza.COTIZADA, formaPago, periodicidad, cuentaDebito, Instant.now());
        this.estado = EstadoPoliza.RENOVADA;
        return sucesora;
    }

    /** Regla central del negocio: un siniestro solo se admite con cobertura activa a la fecha del hecho. */
    public void validarCoberturaEn(LocalDate fechaOcurrencia) {
        if (estado != EstadoPoliza.VIGENTE) {
            throw new ReglaNegocioException("La poliza " + numero + " no otorga cobertura en estado " + estado);
        }
        if (!vigencia.cubre(fechaOcurrencia)) {
            throw new ReglaNegocioException("La fecha del siniestro " + fechaOcurrencia
                    + " esta fuera de la vigencia " + vigencia.inicio() + " a " + vigencia.fin());
        }
    }

    public void validarMontoReclamado(Dinero montoReclamado) {
        if (montoReclamado.esMayorQue(sumaAsegurada)) {
            throw new ReglaNegocioException("El monto reclamado " + montoReclamado
                    + " supera la suma asegurada " + sumaAsegurada);
        }
    }

    /** Valor de cada cuota segun la periodicidad pactada. */
    public Dinero valorCuota() {
        return primaAnual.dividir(periodicidad.cuotasPorAnio());
    }

    public boolean estaVigente() {
        return estado == EstadoPoliza.VIGENTE;
    }

    public UUID id() {
        return id;
    }

    public NumeroPoliza numero() {
        return numero;
    }

    public UUID clienteId() {
        return clienteId;
    }

    public UUID productoId() {
        return productoId;
    }

    public RamoSeguro ramo() {
        return ramo;
    }

    public Dinero sumaAsegurada() {
        return sumaAsegurada;
    }

    public Dinero primaAnual() {
        return primaAnual;
    }

    public List<Cobertura> coberturas() {
        return coberturas;
    }

    public PeriodoVigencia vigencia() {
        return vigencia;
    }

    public EstadoPoliza estado() {
        return estado;
    }

    public FormaPago formaPago() {
        return formaPago;
    }

    public Periodicidad periodicidad() {
        return periodicidad;
    }

    public String cuentaDebito() {
        return cuentaDebito;
    }

    public Instant creadaEn() {
        return creadaEn;
    }

    public String motivoCancelacion() {
        return motivoCancelacion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Poliza otra && id.equals(otra.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
