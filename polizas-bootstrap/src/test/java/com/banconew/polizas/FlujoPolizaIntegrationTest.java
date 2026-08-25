package com.banconew.polizas;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de integracion del flujo completo: alta de cliente, cotizacion, emision,
 * cobro idempotente de la prima y aviso de siniestro.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Flujo extremo a extremo del sistema de polizas")
class FlujoPolizaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("cotiza, emite, cobra la prima de forma idempotente y radica un siniestro")
    void flujoCompleto() throws Exception {
        String clienteJson = """
                {
                  "tipoDocumento": "CEDULA_CIUDADANIA",
                  "numeroDocumento": "1020304050",
                  "nombreCompleto": "Ana Maria Gomez",
                  "correo": "ana.gomez@banconew.com",
                  "fechaNacimiento": "1990-05-20",
                  "cuentaBancaria": "1234567890",
                  "segmento": "PREFERENTE"
                }
                """;

        String respuestaCliente = mockMvc.perform(post("/api/v1/clientes")
                        .contentType(MediaType.APPLICATION_JSON).content(clienteJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cuentaBancaria").value("****7890"))
                .andReturn().getResponse().getContentAsString();
        String clienteId = objectMapper.readTree(respuestaCliente).get("id").asText();

        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").exists());

        String cotizacionJson = """
                {
                  "clienteId": "%s",
                  "codigoProducto": "VID-001",
                  "sumaAsegurada": 100000000,
                  "formaPago": "DEBITO_AUTOMATICO",
                  "periodicidad": "MENSUAL",
                  "factores": { "fumador": "false" }
                }
                """.formatted(clienteId);

        String respuestaCotizacion = mockMvc.perform(post("/api/v1/polizas/cotizaciones")
                        .contentType(MediaType.APPLICATION_JSON).content(cotizacionJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("COTIZADA"))
                .andReturn().getResponse().getContentAsString();
        JsonNode cotizacion = objectMapper.readTree(respuestaCotizacion);
        String polizaId = cotizacion.get("id").asText();
        assertThat(cotizacion.get("primaAnual").decimalValue()).isEqualByComparingTo("332500.00");

        mockMvc.perform(post("/api/v1/polizas/{id}/emision", polizaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("VIGENTE"));

        mockMvc.perform(get("/api/v1/polizas/{id}/pagos", polizaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(12));

        String primerCobro = mockMvc.perform(post("/api/v1/polizas/{id}/pagos", polizaId)
                        .header("Idempotency-Key", "cobro-001")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"numeroCuota\": 1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APLICADO"))
                .andReturn().getResponse().getContentAsString();
        String referencia = objectMapper.readTree(primerCobro).get("referenciaDebito").asText();

        String cobroRepetido = mockMvc.perform(post("/api/v1/polizas/{id}/pagos", polizaId)
                        .header("Idempotency-Key", "cobro-001")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"numeroCuota\": 1}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(objectMapper.readTree(cobroRepetido).get("referenciaDebito").asText()).isEqualTo(referencia);

        String siniestroJson = """
                {
                  "polizaId": "%s",
                  "fechaOcurrencia": "%s",
                  "descripcion": "Incapacidad total y permanente certificada por junta medica",
                  "montoReclamado": 40000000
                }
                """.formatted(polizaId, LocalDate.now());

        mockMvc.perform(post("/api/v1/siniestros")
                        .contentType(MediaType.APPLICATION_JSON).content(siniestroJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("REPORTADO"))
                .andExpect(jsonPath("$.numeroCaso").exists());
    }

    @Test
    @DisplayName("rechaza el siniestro sobre una poliza que no esta vigente")
    void rechazaSiniestroSinCobertura() throws Exception {
        String clienteJson = """
                {
                  "tipoDocumento": "CEDULA_CIUDADANIA",
                  "numeroDocumento": "9988776655",
                  "nombreCompleto": "Carlos Perez",
                  "correo": "carlos.perez@banconew.com",
                  "fechaNacimiento": "1985-03-10",
                  "cuentaBancaria": "9876543210",
                  "segmento": "ESTANDAR"
                }
                """;
        String clienteId = objectMapper.readTree(mockMvc.perform(post("/api/v1/clientes")
                        .contentType(MediaType.APPLICATION_JSON).content(clienteJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("id").asText();

        String cotizacionJson = """
                {
                  "clienteId": "%s",
                  "codigoProducto": "HOG-001",
                  "sumaAsegurada": 80000000,
                  "formaPago": "DEBITO_AUTOMATICO",
                  "periodicidad": "TRIMESTRAL"
                }
                """.formatted(clienteId);
        String polizaId = objectMapper.readTree(mockMvc.perform(post("/api/v1/polizas/cotizaciones")
                        .contentType(MediaType.APPLICATION_JSON).content(cotizacionJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("id").asText();

        String siniestroJson = """
                {
                  "polizaId": "%s",
                  "fechaOcurrencia": "%s",
                  "descripcion": "Danio por inundacion en el primer piso",
                  "montoReclamado": 10000000
                }
                """.formatted(polizaId, LocalDate.now());

        mockMvc.perform(post("/api/v1/siniestros")
                        .contentType(MediaType.APPLICATION_JSON).content(siniestroJson))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").value("REGLA_NEGOCIO"));
    }
}
