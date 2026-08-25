package com.banconew.polizas.application.service;

import com.banconew.polizas.application.dto.CotizarPolizaCommand;
import com.banconew.polizas.application.dto.PolizaResponse;
import com.banconew.polizas.application.port.in.CotizarPolizaUseCase;
import com.banconew.polizas.application.port.out.ClienteRepositoryPort;
import com.banconew.polizas.application.port.out.PolizaRepositoryPort;
import com.banconew.polizas.application.port.out.ProductoSeguroRepositoryPort;
import com.banconew.polizas.domain.exception.RecursoNoEncontradoException;
import com.banconew.polizas.domain.model.Cliente;
import com.banconew.polizas.domain.model.Poliza;
import com.banconew.polizas.domain.model.ProductoSeguro;
import com.banconew.polizas.domain.model.vo.Dinero;
import com.banconew.polizas.domain.model.vo.Moneda;
import com.banconew.polizas.domain.service.PolizaFactory;
import com.banconew.polizas.domain.service.SelectorCalculadoraPrima;
import com.banconew.polizas.domain.service.SolicitudCotizacion;

import java.time.LocalDate;

/**
 * Caso de uso de tarificacion. Orquesta la seleccion de la estrategia de calculo
 * y deja la poliza persistida en estado COTIZADA a la espera de emision.
 */
public class CotizacionService implements CotizarPolizaUseCase {

    private final ClienteRepositoryPort clienteRepository;
    private final ProductoSeguroRepositoryPort productoRepository;
    private final PolizaRepositoryPort polizaRepository;
    private final SelectorCalculadoraPrima selectorCalculadoraPrima;
    private final PolizaFactory polizaFactory;

    public CotizacionService(ClienteRepositoryPort clienteRepository,
                             ProductoSeguroRepositoryPort productoRepository,
                             PolizaRepositoryPort polizaRepository,
                             SelectorCalculadoraPrima selectorCalculadoraPrima,
                             PolizaFactory polizaFactory) {
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
        this.polizaRepository = polizaRepository;
        this.selectorCalculadoraPrima = selectorCalculadoraPrima;
        this.polizaFactory = polizaFactory;
    }

    @Override
    public PolizaResponse cotizar(CotizarPolizaCommand comando) {
        Cliente cliente = clienteRepository.buscarPorId(comando.clienteId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente", comando.clienteId()));
        ProductoSeguro producto = productoRepository.buscarPorCodigo(comando.codigoProducto())
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", comando.codigoProducto()));

        LocalDate inicioVigencia = comando.inicioVigencia() != null ? comando.inicioVigencia() : LocalDate.now();
        Dinero sumaAsegurada = Dinero.de(comando.sumaAsegurada(), Moneda.COP);
        producto.validarSumaAsegurada(sumaAsegurada);

        SolicitudCotizacion solicitud = new SolicitudCotizacion(producto, cliente, sumaAsegurada,
                LocalDate.now(), comando.factores());
        Dinero primaAnual = selectorCalculadoraPrima.cotizar(solicitud);

        long consecutivo = polizaRepository.siguienteConsecutivo(inicioVigencia.getYear());
        Poliza poliza = polizaFactory.crearCotizacion(cliente, producto, sumaAsegurada, primaAnual,
                comando.formaPago(), comando.periodicidad(), inicioVigencia, consecutivo);

        return PolizaResponse.desde(polizaRepository.guardar(poliza));
    }
}
