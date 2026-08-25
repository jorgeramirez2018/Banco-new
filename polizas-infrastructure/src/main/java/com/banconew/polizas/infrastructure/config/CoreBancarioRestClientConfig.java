package com.banconew.polizas.infrastructure.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Cliente HTTP hacia el core bancario con timeouts explicitos.
 * Un timeout acotado es la primera linea de defensa del patron de resiliencia:
 * evita que un core lento agote el pool de hilos del servicio de polizas.
 */
@Configuration
@EnableConfigurationProperties(CoreBancarioProperties.class)
@ConditionalOnProperty(name = "banconew.core-bancario.modo", havingValue = "rest")
public class CoreBancarioRestClientConfig {

    @Bean
    public RestClient coreBancarioRestClient(CoreBancarioProperties propiedades) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout((int) Duration.ofMillis(propiedades.connectTimeoutMs()).toMillis());
        fabrica.setReadTimeout((int) Duration.ofMillis(propiedades.readTimeoutMs()).toMillis());
        return RestClient.builder()
                .baseUrl(propiedades.baseUrl())
                .requestFactory(fabrica)
                .build();
    }
}
