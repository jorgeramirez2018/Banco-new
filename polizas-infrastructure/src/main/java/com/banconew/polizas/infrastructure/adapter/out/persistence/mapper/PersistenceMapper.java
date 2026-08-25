package com.banconew.polizas.infrastructure.adapter.out.persistence.mapper;

import com.banconew.polizas.domain.model.Cliente;
import com.banconew.polizas.domain.model.EstadoPago;
import com.banconew.polizas.domain.model.EstadoPoliza;
import com.banconew.polizas.domain.model.EstadoSiniestro;
import com.banconew.polizas.domain.model.FormaPago;
import com.banconew.polizas.domain.model.PagoPrima;
import com.banconew.polizas.domain.model.Periodicidad;
import com.banconew.polizas.domain.model.Poliza;
import com.banconew.polizas.domain.model.ProductoSeguro;
import com.banconew.polizas.domain.model.RamoSeguro;
import com.banconew.polizas.domain.model.SegmentoCliente;
import com.banconew.polizas.domain.model.Siniestro;
import com.banconew.polizas.domain.model.vo.Cobertura;
import com.banconew.polizas.domain.model.vo.Dinero;
import com.banconew.polizas.domain.model.vo.Documento;
import com.banconew.polizas.domain.model.vo.Moneda;
import com.banconew.polizas.domain.model.vo.NumeroPoliza;
import com.banconew.polizas.domain.model.vo.PeriodoVigencia;
import com.banconew.polizas.domain.model.vo.TipoDocumento;
import com.banconew.polizas.infrastructure.adapter.out.persistence.entity.ClienteJpaEntity;
import com.banconew.polizas.infrastructure.adapter.out.persistence.entity.CoberturaEmbeddable;
import com.banconew.polizas.infrastructure.adapter.out.persistence.entity.PagoPrimaJpaEntity;
import com.banconew.polizas.infrastructure.adapter.out.persistence.entity.PolizaJpaEntity;
import com.banconew.polizas.infrastructure.adapter.out.persistence.entity.ProductoSeguroJpaEntity;
import com.banconew.polizas.infrastructure.adapter.out.persistence.entity.SiniestroJpaEntity;

import java.util.List;

/**
 * Traduce entre el modelo de dominio y el modelo relacional.
 * Gracias a este mapeo el dominio no conoce JPA y puede evolucionar sin arrastrar el esquema.
 */
public final class PersistenceMapper {

    private PersistenceMapper() {
    }

    public static ClienteJpaEntity aEntidad(Cliente cliente) {
        return new ClienteJpaEntity(cliente.id(), cliente.documento().tipo().name(),
                cliente.documento().numero(), cliente.nombreCompleto(), cliente.correo(),
                cliente.fechaNacimiento(), cliente.cuentaBancaria(), cliente.segmento().name());
    }

    public static Cliente aDominio(ClienteJpaEntity entidad) {
        return new Cliente(entidad.getId(),
                new Documento(TipoDocumento.valueOf(entidad.getTipoDocumento()), entidad.getNumeroDocumento()),
                entidad.getNombreCompleto(), entidad.getCorreo(), entidad.getFechaNacimiento(),
                entidad.getCuentaBancaria(), SegmentoCliente.valueOf(entidad.getSegmento()));
    }

    public static ProductoSeguroJpaEntity aEntidad(ProductoSeguro producto) {
        return new ProductoSeguroJpaEntity(producto.id(), producto.codigo(), producto.nombre(),
                producto.ramo().name(), producto.tasaBasePorMil(), producto.sumaAseguradaMinima().valor(),
                producto.sumaAseguradaMaxima().valor(), producto.sumaAseguradaMinima().moneda().name(),
                producto.plazoMeses(), producto.activo(), aEmbebidas(producto.coberturasBase()));
    }

    public static ProductoSeguro aDominio(ProductoSeguroJpaEntity entidad) {
        Moneda moneda = Moneda.valueOf(entidad.getMoneda());
        return new ProductoSeguro(entidad.getId(), entidad.getCodigo(), entidad.getNombre(),
                RamoSeguro.valueOf(entidad.getRamo()), entidad.getTasaBasePorMil(),
                Dinero.de(entidad.getSumaMinima(), moneda), Dinero.de(entidad.getSumaMaxima(), moneda),
                aCoberturas(entidad.getCoberturas()), entidad.getPlazoMeses(), entidad.isActivo());
    }

    public static PolizaJpaEntity aEntidad(Poliza poliza) {
        return new PolizaJpaEntity(poliza.id(), poliza.numero().valor(), poliza.clienteId(), poliza.productoId(),
                poliza.ramo().name(), poliza.sumaAsegurada().valor(), poliza.primaAnual().valor(),
                poliza.primaAnual().moneda().name(), poliza.vigencia().inicio(), poliza.vigencia().fin(),
                poliza.estado().name(), poliza.formaPago().name(), poliza.periodicidad().name(),
                poliza.cuentaDebito(), poliza.creadaEn(), poliza.motivoCancelacion(),
                aEmbebidas(poliza.coberturas()));
    }

    public static Poliza aDominio(PolizaJpaEntity entidad) {
        Moneda moneda = Moneda.valueOf(entidad.getMoneda());
        Poliza poliza = new Poliza(entidad.getId(), new NumeroPoliza(entidad.getNumeroPoliza()),
                entidad.getClienteId(), entidad.getProductoId(), RamoSeguro.valueOf(entidad.getRamo()),
                Dinero.de(entidad.getSumaAsegurada(), moneda), Dinero.de(entidad.getPrimaAnual(), moneda),
                aCoberturas(entidad.getCoberturas()),
                new PeriodoVigencia(entidad.getInicioVigencia(), entidad.getFinVigencia()),
                EstadoPoliza.valueOf(entidad.getEstado()), FormaPago.valueOf(entidad.getFormaPago()),
                Periodicidad.valueOf(entidad.getPeriodicidad()), entidad.getCuentaDebito(), entidad.getCreadaEn());
        return poliza;
    }

    public static PagoPrimaJpaEntity aEntidad(PagoPrima pago) {
        return new PagoPrimaJpaEntity(pago.id(), pago.polizaId(), pago.numeroCuota(), pago.monto().valor(),
                pago.monto().moneda().name(), pago.fechaVencimiento(), pago.estado().name(),
                pago.referenciaDebito(), pago.fechaAplicacion(), pago.claveIdempotencia(), pago.motivoRechazo());
    }

    public static PagoPrima aDominio(PagoPrimaJpaEntity entidad) {
        return new PagoPrima(entidad.getId(), entidad.getPolizaId(), entidad.getNumeroCuota(),
                Dinero.de(entidad.getMonto(), Moneda.valueOf(entidad.getMoneda())), entidad.getFechaVencimiento(),
                EstadoPago.valueOf(entidad.getEstado()), entidad.getReferenciaDebito(),
                entidad.getFechaAplicacion(), entidad.getClaveIdempotencia(), entidad.getMotivoRechazo());
    }

    public static SiniestroJpaEntity aEntidad(Siniestro siniestro) {
        return new SiniestroJpaEntity(siniestro.id(), siniestro.numeroCaso(), siniestro.polizaId(),
                siniestro.fechaOcurrencia(), siniestro.fechaReporte(), siniestro.descripcion(),
                siniestro.montoReclamado().valor(),
                siniestro.montoAprobado() == null ? null : siniestro.montoAprobado().valor(),
                siniestro.montoReclamado().moneda().name(), siniestro.estado().name(), siniestro.motivoDecision());
    }

    public static Siniestro aDominio(SiniestroJpaEntity entidad) {
        Moneda moneda = Moneda.valueOf(entidad.getMoneda());
        return new Siniestro(entidad.getId(), entidad.getNumeroCaso(), entidad.getPolizaId(),
                entidad.getFechaOcurrencia(), entidad.getFechaReporte(), entidad.getDescripcion(),
                Dinero.de(entidad.getMontoReclamado(), moneda),
                EstadoSiniestro.valueOf(entidad.getEstado()),
                entidad.getMontoAprobado() == null ? null : Dinero.de(entidad.getMontoAprobado(), moneda),
                entidad.getMotivoDecision());
    }

    private static List<CoberturaEmbeddable> aEmbebidas(List<Cobertura> coberturas) {
        return coberturas.stream()
                .map(cobertura -> new CoberturaEmbeddable(cobertura.nombre(),
                        cobertura.limiteAsegurado().valor(), cobertura.limiteAsegurado().moneda().name(),
                        cobertura.deduciblePorcentaje()))
                .toList();
    }

    private static List<Cobertura> aCoberturas(List<CoberturaEmbeddable> embebidas) {
        return embebidas.stream()
                .map(embebida -> new Cobertura(embebida.getNombre(),
                        Dinero.de(embebida.getLimiteAsegurado(), Moneda.valueOf(embebida.getMoneda())),
                        embebida.getDeduciblePorcentaje()))
                .toList();
    }
}
