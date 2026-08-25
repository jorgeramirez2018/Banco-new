package com.banconew.polizas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Modulo de arranque. Es el unico que conoce todas las capas y las ensambla,
 * manteniendo la regla de dependencia hacia adentro del resto del sistema.
 */
@SpringBootApplication(scanBasePackages = "com.banconew.polizas")
public class PolizasApplication {

    public static void main(String[] args) {
        SpringApplication.run(PolizasApplication.class, args);
    }
}
