package com.banconew.polizas.application.port.in;

import com.banconew.polizas.application.dto.ProductoResponse;

import java.util.List;

public interface ConsultarProductosUseCase {

    List<ProductoResponse> listarActivos();
}
