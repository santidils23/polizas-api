package com.prueba.polizas;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PolizasApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void rechazaRequestSinApiKey() throws Exception {
        mockMvc.perform(get("/polizas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listaPolizasFiltradasPorTipoYEstado() throws Exception {
        mockMvc.perform(get("/polizas")
                        .header("x-api-key", "123456")
                        .param("tipo", "INDIVIDUAL")
                        .param("estado", "ACTIVA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo", is("INDIVIDUAL")))
                .andExpect(jsonPath("$[0].estado", is("ACTIVA")));
    }

    @Test
    void noPermiteAgregarRiesgoAPolizaIndividual() throws Exception {
        String request = "{\"direccionInmueble\":\"Calle 1\",\"arrendatario\":\"Juan\",\"arrendador\":\"Pedro\",\"canonMensual\":1000000}";

        mockMvc.perform(post("/polizas/1/riesgos")
                        .header("x-api-key", "123456")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Solo las polizas colectivas permiten agregar riesgos")));
    }

    @Test
    void cancelarPolizaCancelaSusRiesgos() throws Exception {
        mockMvc.perform(post("/polizas/2/cancelar")
                        .header("x-api-key", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("CANCELADA")));

        mockMvc.perform(get("/polizas/2/riesgos")
                        .header("x-api-key", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado", is("CANCELADO")));
    }
}
