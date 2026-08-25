package com.banconew.polizas;

import com.banconew.polizas.infrastructure.adapter.out.persistence.entity.CoberturaEmbeddable;
import com.banconew.polizas.infrastructure.adapter.out.persistence.entity.ProductoSeguroJpaEntity;
import com.banconew.polizas.infrastructure.adapter.out.persistence.repository.ProductoSeguroJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** Carga el catalogo comercial minimo para poder demostrar el prototipo. */
@Configuration
public class CargaCatalogoInicial {

    private static final Logger LOG = LoggerFactory.getLogger(CargaCatalogoInicial.class);

    @Bean
    public ApplicationRunner cargarCatalogo(ProductoSeguroJpaRepository repositorio) {
        return args -> {
            if (repositorio.count() > 0) {
                return;
            }
            repositorio.saveAll(List.of(
                    new ProductoSeguroJpaEntity(UUID.randomUUID(), "VID-001", "Vida Protegida BancoNew", "VIDA",
                            new BigDecimal("3.5000"), new BigDecimal("10000000.00"), new BigDecimal("500000000.00"),
                            "COP", 12, true, List.of(
                            new CoberturaEmbeddable("Fallecimiento por cualquier causa",
                                    new BigDecimal("500000000.00"), "COP", new BigDecimal("0.0000")),
                            new CoberturaEmbeddable("Incapacidad total y permanente",
                                    new BigDecimal("250000000.00"), "COP", new BigDecimal("0.0500")))),
                    new ProductoSeguroJpaEntity(UUID.randomUUID(), "AUT-001", "Autos Todo Riesgo BancoNew", "AUTOMOVIL",
                            new BigDecimal("28.0000"), new BigDecimal("15000000.00"), new BigDecimal("300000000.00"),
                            "COP", 12, true, List.of(
                            new CoberturaEmbeddable("Perdida total por danios",
                                    new BigDecimal("300000000.00"), "COP", new BigDecimal("0.1000")),
                            new CoberturaEmbeddable("Responsabilidad civil extracontractual",
                                    new BigDecimal("200000000.00"), "COP", new BigDecimal("0.0000")),
                            new CoberturaEmbeddable("Hurto total",
                                    new BigDecimal("300000000.00"), "COP", new BigDecimal("0.1000")))),
                    new ProductoSeguroJpaEntity(UUID.randomUUID(), "HOG-001", "Hogar Seguro BancoNew", "HOGAR",
                            new BigDecimal("4.2000"), new BigDecimal("20000000.00"), new BigDecimal("800000000.00"),
                            "COP", 12, true, List.of(
                            new CoberturaEmbeddable("Incendio y terremoto",
                                    new BigDecimal("800000000.00"), "COP", new BigDecimal("0.0200")),
                            new CoberturaEmbeddable("Contenidos del inmueble",
                                    new BigDecimal("120000000.00"), "COP", new BigDecimal("0.1000")))),
                    new ProductoSeguroJpaEntity(UUID.randomUUID(), "DES-001", "Proteccion Desempleo BancoNew", "DESEMPLEO",
                            new BigDecimal("12.0000"), new BigDecimal("3000000.00"), new BigDecimal("60000000.00"),
                            "COP", 12, true, List.of(
                            new CoberturaEmbeddable("Renta mensual por desempleo involuntario",
                                    new BigDecimal("60000000.00"), "COP", new BigDecimal("0.0000"))))));
            LOG.info("Catalogo inicial cargado con {} productos", repositorio.count());
        };
    }
}
