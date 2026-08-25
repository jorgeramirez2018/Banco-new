package com.banconew.polizas.application.dto;

import com.banconew.polizas.domain.model.ProductoSeguro;
import com.banconew.polizas.domain.model.RamoSeguro;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ProductoResponse(UUID id,
                               String codigo,
                               String nombre,
                               RamoSeguro ramo,
                               BigDecimal tasaBasePorMil,
                               BigDecimal sumaMinima,
                               BigDecimal sumaMaxima,
                               int plazoMeses,
                               List<CoberturaResponse> coberturas) {

    public static ProductoResponse desde(ProductoSeguro producto) {
        return new ProductoResponse(producto.id(), producto.codigo(), producto.nombre(), producto.ramo(),
                producto.tasaBasePorMil(), producto.sumaAseguradaMinima().valor(),
                producto.sumaAseguradaMaxima().valor(), producto.plazoMeses(),
                producto.coberturasBase().stream().map(CoberturaResponse::desde).toList());
    }
}
