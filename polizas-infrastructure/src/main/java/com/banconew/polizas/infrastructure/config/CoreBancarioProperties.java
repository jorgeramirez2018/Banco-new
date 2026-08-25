package com.banconew.polizas.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Patron External Configuration Store: los parametros de integracion se inyectan
 * desde el entorno (ConfigMap o Secret en Kubernetes) y no se compilan en el artefacto.
 */
@ConfigurationProperties(prefix = "banconew.core-bancario")
public record CoreBancarioProperties(String modo, String baseUrl, long connectTimeoutMs, long readTimeoutMs) {

    public CoreBancarioProperties {
        modo = modo == null ? "simulado" : modo;
        baseUrl = baseUrl == null ? "http://core-bancario:8081/api" : baseUrl;
        connectTimeoutMs = connectTimeoutMs <= 0 ? 2000 : connectTimeoutMs;
        readTimeoutMs = readTimeoutMs <= 0 ? 3000 : readTimeoutMs;
    }
}
