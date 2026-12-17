package com.banco.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * F6: prueba de integracion. Levanta el contexto completo con base H2 en memoria
 * y recorre los casos de uso del enunciado de punta a punta (controlador -> servicio -> JPA).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BancoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void flujoCompletoClienteCuentaMovimientosYReporte() throws Exception {
        // 1. Creacion de cliente
        postJson("/clientes", """
                {"clienteId":"mmontalvo","nombre":"Marianela Montalvo","genero":"F","edad":35,
                 "identificacion":"1700000002","direccion":"Amazonas y NNUU","telefono":"097548965",
                 "contrasena":"5678","estado":true}
                """);

        // 2. Creacion de cuentas
        postJson("/cuentas", """
                {"numeroCuenta":"225487","tipoCuenta":"Corriente","saldoInicial":100,"estado":true,"clienteId":"mmontalvo"}
                """);
        postJson("/cuentas", """
                {"numeroCuenta":"496825","tipoCuenta":"Ahorros","saldoInicial":540,"estado":true,"clienteId":"mmontalvo"}
                """);

        // 4. Movimientos: deposito de 600 y retiro de 540
        mockMvc.perform(post("/movimientos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroCuenta\":\"225487\",\"valor\":600,\"fecha\":\"2022-02-10T10:00:00\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldo").value(700));
        mockMvc.perform(post("/movimientos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroCuenta\":\"496825\",\"valor\":-540,\"fecha\":\"2022-02-08T09:00:00\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldo").value(0));

        // F3: sin saldo
        mockMvc.perform(post("/movimientos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroCuenta\":\"496825\",\"valor\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Saldo no disponible"));

        mockMvc.perform(get("/cuentas/225487"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoInicial").value(100))
                .andExpect(jsonPath("$.saldoDisponible").value(700));

        // F4: estado de cuenta
        mockMvc.perform(get("/reportes")
                        .param("clienteId", "mmontalvo")
                        .param("fecha", "2022-02-01,2022-02-28"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cliente").value("Marianela Montalvo"))
                .andExpect(jsonPath("$.cuentas", hasSize(2)))
                .andExpect(jsonPath("$.movimientos", hasSize(2)))
                .andExpect(jsonPath("$.movimientos[0].fecha").value("8/2/2022"))
                .andExpect(jsonPath("$.movimientos[0].movimiento").value(-540))
                .andExpect(jsonPath("$.movimientos[1].numeroCuenta").value("225487"))
                .andExpect(jsonPath("$.movimientos[1].saldoDisponible").value(700));
    }

    @Test
    void eliminarUltimoMovimientoRevierteSaldo() throws Exception {
        postJson("/clientes", """
                {"clienteId":"jlema","nombre":"Jose Lema","identificacion":"1700000001",
                 "direccion":"Otavalo sn y principal","telefono":"098254785","contrasena":"1234"}
                """);
        postJson("/cuentas", """
                {"numeroCuenta":"478758","tipoCuenta":"Ahorro","saldoInicial":2000,"clienteId":"jlema"}
                """);
        String body = mockMvc.perform(post("/movimientos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroCuenta\":\"478758\",\"valor\":-575}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldo").value(1425))
                .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(delete("/movimientos/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/cuentas/478758"))
                .andExpect(jsonPath("$.saldoDisponible").value(2000));
    }

    private void postJson(String url, String json) throws Exception {
        mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }
}
