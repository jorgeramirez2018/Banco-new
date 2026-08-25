package com.banconew.polizas.domain.model;

import com.banconew.polizas.domain.exception.ReglaNegocioException;
import com.banconew.polizas.domain.model.vo.Cobertura;
import com.banconew.polizas.domain.model.vo.Dinero;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Agregado que describe un producto asegurador del catalogo.
 * La tasa base se expresa por mil sobre la suma asegurada.
 */
public class ProductoSeguro {

    private final UUID id;
    private final String codigo;
    private final String nombre;
    private final RamoSeguro ramo;
    private final BigDecimal tasaBasePorMil;
    private final Dinero sumaAseguradaMinima;
    private final Dinero sumaAseguradaMaxima;
    private final List<Cobertura> coberturasBase;
    private final int plazoMeses;
    private boolean activo;

    public ProductoSeguro(UUID id, String codigo, String nombre, RamoSeguro ramo, BigDecimal tasaBasePorMil,
                          Dinero sumaAseguradaMinima, Dinero sumaAseguradaMaxima,
                          List<Cobertura> coberturasBase, int plazoMeses, boolean activo) {
        this.id = Objects.requireNonNull(id, "El identificador del producto es obligatorio");
        this.codigo = Objects.requireNonNull(codigo, "El codigo del producto es obligatorio");
        this.nombre = Objects.requireNonNull(nombre, "El nombre del producto es obligatorio");
        this.ramo = Objects.requireNonNull(ramo, "El ramo es obligatorio");
        this.tasaBasePorMil = Objects.requireNonNull(tasaBasePorMil, "La tasa base es obligatoria");
        this.sumaAseguradaMinima = Objects.requireNonNull(sumaAseguradaMinima, "La suma minima es obligatoria");
        this.sumaAseguradaMaxima = Objects.requireNonNull(sumaAseguradaMaxima, "La suma maxima es obligatoria");
        this.coberturasBase = List.copyOf(Objects.requireNonNull(coberturasBase, "Las coberturas son obligatorias"));
        this.plazoMeses = plazoMeses;
        this.activo = activo;
        if (tasaBasePorMil.signum() <= 0) {
            throw new ReglaNegocioException("La tasa base debe ser positiva");
        }
        if (plazoMeses <= 0) {
            throw new ReglaNegocioException("El plazo del producto debe ser positivo");
        }
        if (sumaAseguradaMaxima.esMenorQue(sumaAseguradaMinima)) {
            throw new ReglaNegocioException("La suma maxima no puede ser menor que la minima");
        }
    }

    /** Verifica que la suma solicitada este dentro de los limites suscritos del producto. */
    public void validarSumaAsegurada(Dinero sumaSolicitada) {
        if (!activo) {
            throw new ReglaNegocioException("El producto " + codigo + " no esta disponible para venta");
        }
        if (sumaSolicitada.esMenorQue(sumaAseguradaMinima) || sumaSolicitada.esMayorQue(sumaAseguradaMaxima)) {
            throw new ReglaNegocioException("La suma asegurada debe estar entre " + sumaAseguradaMinima
                    + " y " + sumaAseguradaMaxima);
        }
    }

    public void descontinuar() {
        this.activo = false;
    }

    public UUID id() {
        return id;
    }

    public String codigo() {
        return codigo;
    }

    public String nombre() {
        return nombre;
    }

    public RamoSeguro ramo() {
        return ramo;
    }

    public BigDecimal tasaBasePorMil() {
        return tasaBasePorMil;
    }

    public Dinero sumaAseguradaMinima() {
        return sumaAseguradaMinima;
    }

    public Dinero sumaAseguradaMaxima() {
        return sumaAseguradaMaxima;
    }

    public List<Cobertura> coberturasBase() {
        return coberturasBase;
    }

    public int plazoMeses() {
        return plazoMeses;
    }

    public boolean activo() {
        return activo;
    }
}
