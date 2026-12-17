package com.banco.controller;

import com.banco.dto.ClienteResponse;
import com.banco.exception.ResourceNotFoundException;
import com.banco.service.ClienteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pruebas unitarias del endpoint /clientes (capa web aislada, servicio simulado). */
@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClienteService clienteService;

    @Test
    void crearClienteDevuelve201SinContrasena() throws Exception {
        when(clienteService.crear(any())).thenReturn(new ClienteResponse(1L, "jlema", "Jose Lema", "M", 30,
                "1712345678", "Otavalo sn y principal", "098254785", true));

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId":"jlema","nombre":"Jose Lema","genero":"M","edad":30,
                                 "identificacion":"1712345678","direccion":"Otavalo sn y principal",
                                 "telefono":"098254785","contrasena":"1234","estado":true}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/clientes/jlema"))
                .andExpect(jsonPath("$.clienteId").value("jlema"))
                .andExpect(jsonPath("$.nombre").value("Jose Lema"))
                .andExpect(jsonPath("$.contrasena").doesNotExist());
    }

    @Test
    void crearClienteSinCamposObligatoriosDevuelve400() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Datos de entrada no validos"))
                .andExpect(jsonPath("$.detalles").isArray());
        verifyNoInteractions(clienteService);
    }

    @Test
    void obtenerClienteInexistenteDevuelve404() throws Exception {
        when(clienteService.obtener("noexiste")).thenThrow(new ResourceNotFoundException("Cliente", "noexiste"));

        mockMvc.perform(get("/clientes/noexiste"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Cliente no encontrado: noexiste"));
    }
}
