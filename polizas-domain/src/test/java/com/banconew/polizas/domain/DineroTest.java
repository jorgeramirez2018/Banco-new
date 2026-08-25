package com.banconew.polizas.domain;

import com.banconew.polizas.domain.model.vo.Dinero;
import com.banconew.polizas.domain.model.vo.Moneda;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Objeto de valor Dinero")
class DineroTest {

    @Test
    @DisplayName("normaliza la escala a dos decimales")
    void normalizaEscala() {
        Dinero importe = Dinero.de(new BigDecimal("1000.456"), Moneda.COP);

        assertThat(importe.valor()).isEqualByComparingTo("1000.46");
    }

    @Test
    @DisplayName("rechaza importes negativos")
    void rechazaNegativos() {
        assertThatThrownBy(() -> Dinero.cop(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no puede ser negativo");
    }

    @Test
    @DisplayName("impide operar entre monedas distintas")
    void impideMezclarMonedas() {
        Dinero pesos = Dinero.cop(100);
        Dinero dolares = Dinero.de(new BigDecimal("100"), Moneda.USD);

        assertThatThrownBy(() -> pesos.sumar(dolares))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("monedas distintas");
    }

    @Test
    @DisplayName("divide la prima anual en cuotas exactas")
    void divideEnCuotas() {
        Dinero primaAnual = Dinero.cop(1_200_000);

        assertThat(primaAnual.dividir(12).valor()).isEqualByComparingTo("100000.00");
    }
}
