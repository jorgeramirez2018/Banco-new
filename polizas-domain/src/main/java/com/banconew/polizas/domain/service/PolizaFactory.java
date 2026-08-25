package com.banconew.polizas.domain.service;

import com.banconew.polizas.domain.model.Cliente;
import com.banconew.polizas.domain.model.EstadoPoliza;
import com.banconew.polizas.domain.model.FormaPago;
import com.banconew.polizas.domain.model.PagoPrima;
import com.banconew.polizas.domain.model.Periodicidad;
import com.banconew.polizas.domain.model.Poliza;
import com.banconew.polizas.domain.model.ProductoSeguro;
import com.banconew.polizas.domain.model.vo.Dinero;
import com.banconew.polizas.domain.model.vo.NumeroPoliza;
import com.banconew.polizas.domain.model.vo.PeriodoVigencia;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Patron Factory: centraliza el ensamblaje de una poliza consistente y de su plan de cuotas,
 * de modo que ningun caso de uso construya el agregado a mano.
 */
public class PolizaFactory {

    public Poliza crearCotizacion(Cliente cliente, ProductoSeguro producto, Dinero sumaAsegurada,
                                  Dinero primaAnual, FormaPago formaPago, Periodicidad periodicidad,
                                  LocalDate inicioVigencia, long consecutivo) {
        producto.validarSumaAsegurada(sumaAsegurada);
        NumeroPoliza numero = NumeroPoliza.generar(inicioVigencia.getYear(), consecutivo);
        PeriodoVigencia vigencia = PeriodoVigencia.desde(inicioVigencia, producto.plazoMeses());
        String cuentaDebito = formaPago == FormaPago.DEBITO_AUTOMATICO ? cliente.cuentaBancaria() : null;
        return new Poliza(UUID.randomUUID(), numero, cliente.id(), producto.id(), producto.ramo(),
                sumaAsegurada, primaAnual, producto.coberturasBase(), vigencia, EstadoPoliza.COTIZADA,
                formaPago, periodicidad, cuentaDebito, Instant.now());
    }

    /** Genera el plan de cuotas de la poliza segun su periodicidad. */
    public List<PagoPrima> generarPlanDeCuotas(Poliza poliza) {
        List<PagoPrima> cuotas = new ArrayList<>();
        int totalCuotas = poliza.periodicidad().cuotasPorAnio();
        int mesesEntreCuotas = poliza.periodicidad().mesesEntreCuotas();
        Dinero valorCuota = poliza.valorCuota();
        for (int numeroCuota = 1; numeroCuota <= totalCuotas; numeroCuota++) {
            LocalDate vencimiento = poliza.vigencia().inicio().plusMonths((long) (numeroCuota - 1) * mesesEntreCuotas);
            cuotas.add(PagoPrima.programar(poliza.id(), numeroCuota, valorCuota, vencimiento));
        }
        return cuotas;
    }
}
