package com.banconew.polizas.infrastructure.config;

import com.banconew.polizas.application.port.out.ClienteRepositoryPort;
import com.banconew.polizas.application.port.out.CoreBancarioPort;
import com.banconew.polizas.application.port.out.GestorTransaccional;
import com.banconew.polizas.application.port.out.NotificacionPort;
import com.banconew.polizas.application.port.out.PagoPrimaRepositoryPort;
import com.banconew.polizas.application.port.out.PolizaRepositoryPort;
import com.banconew.polizas.application.port.out.ProductoSeguroRepositoryPort;
import com.banconew.polizas.application.port.out.PublicadorEventosPort;
import com.banconew.polizas.application.port.out.SiniestroRepositoryPort;
import com.banconew.polizas.application.service.ClienteService;
import com.banconew.polizas.application.service.CotizacionService;
import com.banconew.polizas.application.service.PagoPrimaService;
import com.banconew.polizas.application.service.PolizaService;
import com.banconew.polizas.application.service.ProductoService;
import com.banconew.polizas.application.service.SiniestroService;
import com.banconew.polizas.domain.service.CalculadoraPrima;
import com.banconew.polizas.domain.service.CalculadoraPrimaAutomovil;
import com.banconew.polizas.domain.service.CalculadoraPrimaDesempleo;
import com.banconew.polizas.domain.service.CalculadoraPrimaHogar;
import com.banconew.polizas.domain.service.CalculadoraPrimaVida;
import com.banconew.polizas.domain.service.PolizaFactory;
import com.banconew.polizas.domain.service.SelectorCalculadoraPrima;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Punto unico de ensamblaje de la hexagonal.
 * El dominio y la aplicacion no llevan anotaciones de Spring: es la infraestructura
 * la que decide como instanciarlos y que adaptador enchufar en cada puerto.
 */
@Configuration
public class BeanConfiguration {

    @Bean
    public SelectorCalculadoraPrima selectorCalculadoraPrima() {
        List<CalculadoraPrima> estrategias = List.of(
                new CalculadoraPrimaVida(),
                new CalculadoraPrimaAutomovil(),
                new CalculadoraPrimaHogar(),
                new CalculadoraPrimaDesempleo());
        return new SelectorCalculadoraPrima(estrategias);
    }

    @Bean
    public PolizaFactory polizaFactory() {
        return new PolizaFactory();
    }

    @Bean
    public ClienteService clienteService(ClienteRepositoryPort clienteRepository, CoreBancarioPort coreBancario) {
        return new ClienteService(clienteRepository, coreBancario);
    }

    @Bean
    public ProductoService productoService(ProductoSeguroRepositoryPort productoRepository) {
        return new ProductoService(productoRepository);
    }

    @Bean
    public CotizacionService cotizacionService(ClienteRepositoryPort clienteRepository,
                                               ProductoSeguroRepositoryPort productoRepository,
                                               PolizaRepositoryPort polizaRepository,
                                               SelectorCalculadoraPrima selectorCalculadoraPrima,
                                               PolizaFactory polizaFactory) {
        return new CotizacionService(clienteRepository, productoRepository, polizaRepository,
                selectorCalculadoraPrima, polizaFactory);
    }

    @Bean
    public PolizaService polizaService(PolizaRepositoryPort polizaRepository,
                                       ClienteRepositoryPort clienteRepository,
                                       ProductoSeguroRepositoryPort productoRepository,
                                       PagoPrimaRepositoryPort pagoRepository,
                                       CoreBancarioPort coreBancario,
                                       NotificacionPort notificaciones,
                                       PublicadorEventosPort publicador,
                                       PolizaFactory polizaFactory,
                                       SelectorCalculadoraPrima selectorCalculadoraPrima,
                                       GestorTransaccional transacciones) {
        return new PolizaService(polizaRepository, clienteRepository, productoRepository, pagoRepository,
                coreBancario, notificaciones, publicador, polizaFactory, selectorCalculadoraPrima, transacciones);
    }

    @Bean
    public PagoPrimaService pagoPrimaService(PagoPrimaRepositoryPort pagoRepository,
                                             PolizaRepositoryPort polizaRepository,
                                             ClienteRepositoryPort clienteRepository,
                                             CoreBancarioPort coreBancario,
                                             NotificacionPort notificaciones,
                                             PublicadorEventosPort publicador,
                                             GestorTransaccional transacciones) {
        return new PagoPrimaService(pagoRepository, polizaRepository, clienteRepository, coreBancario,
                notificaciones, publicador, transacciones);
    }

    @Bean
    public SiniestroService siniestroService(SiniestroRepositoryPort siniestroRepository,
                                             PolizaRepositoryPort polizaRepository,
                                             ClienteRepositoryPort clienteRepository,
                                             CoreBancarioPort coreBancario,
                                             NotificacionPort notificaciones,
                                             PublicadorEventosPort publicador,
                                             GestorTransaccional transacciones) {
        return new SiniestroService(siniestroRepository, polizaRepository, clienteRepository, coreBancario,
                notificaciones, publicador, transacciones);
    }
}
