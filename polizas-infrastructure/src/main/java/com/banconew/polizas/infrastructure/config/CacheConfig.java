package com.banconew.polizas.infrastructure.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Habilita el patron Cache-Aside sobre el catalogo de productos.
 * En la nube este gestor se sustituye por Redis sin cambiar el codigo de negocio.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public ConcurrentMapCacheManager cacheManager() {
        return new ConcurrentMapCacheManager("productos");
    }
}
