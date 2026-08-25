package com.banconew.polizas.domain;

import com.banconew.polizas.domain.exception.ReglaNegocioException;
import com.banconew.polizas.domain.model.Cliente;
import com.banconew.polizas.domain.model.ProductoSeguro;
import com.banconew.polizas.domain.model.RamoSeguro;
import com.banconew.polizas.domain.model.SegmentoCliente;
import com.banconew.polizas.domain.model.vo.Cobertura;
import com.banconew.polizas.domain.model.vo.Dinero;
import com.banconew.polizas.domain.model.vo.Documento;
import com.banconew.polizas.domain.model.vo.TipoDocumento;
import com.banconew.polizas.domain.service.CalculadoraPrimaAutomovil;
import com.banconew.polizas.domain.service.CalculadoraPrimaVida;
import com.banconew.polizas.domain.service.SelectorCalculadoraPrima;
import com.banconew.polizas.domain.service.SolicitudCotizacion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Estrategias de calculo de prima")
class CalculadoraPrimaTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 1, 15);

    private Cliente clienteDe(int anioNacimiento, SegmentoCliente segmento) {
        return new Cliente(UUID.randomUUID(), new Documento(TipoDocumento.CEDULA_CIUDADANIA, "1020304050"),
                "Ana Gomez", "ana.gomez@banconew.com", LocalDate.of(anioNacimiento, 5, 20),
                "1234567890", segmento);
    }

    private ProductoSeguro productoDe(RamoSeguro ramo, String tasa) {
        return new ProductoSeguro(UUID.randomUUID(), "PRD-1", "Producto de prueba", ramo, new BigDecimal(tasa),
                Dinero.cop(1_000_000), Dinero.cop(1_000_000_000),
                List.of(new Cobertura("Amparo basico", Dinero.cop(1_000_000_000), BigDecimal.ZERO)), 12, true);
    }

    @Test
    @DisplayName("vida: la prima tecnica es la suma asegurada por la tasa por mil")
    void primaTecnicaVida() {
        SolicitudCotizacion solicitud = new SolicitudCotizacion(productoDe(RamoSeguro.VIDA, "3.5"),
                clienteDe(1990, SegmentoCliente.ESTANDAR), Dinero.cop(100_000_000), FECHA, Map.of());

        Dinero prima = new CalculadoraPrimaVida().calcular(solicitud);

        assertThat(prima.valor()).isEqualByComparingTo("350000.00");
    }

    @Test
    @DisplayName("vida: recarga la prima del fumador mayor de 45 anios")
    void recargaFumadorMayor() {
        SolicitudCotizacion solicitud = new SolicitudCotizacion(productoDe(RamoSeguro.VIDA, "3.5"),
                clienteDe(1975, SegmentoCliente.ESTANDAR), Dinero.cop(100_000_000), FECHA,
                Map.of("fumador", "true"));

        Dinero prima = new CalculadoraPrimaVida().calcular(solicitud);

        assertThat(prima.valor()).isEqualByComparingTo("661500.00");
    }

    @Test
    @DisplayName("aplica el descuento del segmento patrimonial")
    void aplicaDescuentoDeSegmento() {
        SolicitudCotizacion solicitud = new SolicitudCotizacion(productoDe(RamoSeguro.VIDA, "3.5"),
                clienteDe(1990, SegmentoCliente.PATRIMONIAL), Dinero.cop(100_000_000), FECHA, Map.of());

        Dinero prima = new CalculadoraPrimaVida().calcular(solicitud);

        assertThat(prima.valor()).isEqualByComparingTo("315000.00");
    }

    @Test
    @DisplayName("automovil: recarga por vehiculo antiguo de uso publico")
    void recargaAutomovil() {
        SolicitudCotizacion solicitud = new SolicitudCotizacion(productoDe(RamoSeguro.AUTOMOVIL, "28.0"),
                clienteDe(1990, SegmentoCliente.ESTANDAR), Dinero.cop(50_000_000), FECHA,
                Map.of("anioVehiculo", "2010", "uso", "PUBLICO"));

        Dinero prima = new CalculadoraPrimaAutomovil().calcular(solicitud);

        assertThat(prima.valor()).isEqualByComparingTo("3248000.00");
    }

    @Test
    @DisplayName("el selector resuelve la estrategia del ramo y falla si no existe")
    void selectorResuelveEstrategia() {
        SelectorCalculadoraPrima selector = new SelectorCalculadoraPrima(
                List.of(new CalculadoraPrimaVida(), new CalculadoraPrimaAutomovil()));

        assertThat(selector.para(RamoSeguro.VIDA)).isInstanceOf(CalculadoraPrimaVida.class);
        assertThatThrownBy(() -> selector.para(RamoSeguro.HOGAR))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("tarifario");
    }
}
