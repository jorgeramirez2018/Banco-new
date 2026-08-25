package com.banconew.polizas.infrastructure.adapter.in.rest;

import com.banconew.polizas.application.dto.ProductoResponse;
import com.banconew.polizas.application.port.in.ConsultarProductosUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Adaptador de entrada REST para el catalogo de productos. */
@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Catalogo de productos de seguros")
public class ProductoController {

    private final ConsultarProductosUseCase consultarProductos;

    public ProductoController(ConsultarProductosUseCase consultarProductos) {
        this.consultarProductos = consultarProductos;
    }

    @GetMapping
    @Operation(summary = "Lista los productos disponibles para la venta")
    public List<ProductoResponse> listar() {
        return consultarProductos.listarActivos();
    }
}
