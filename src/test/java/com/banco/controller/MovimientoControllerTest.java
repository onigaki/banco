package com.banco.controller;

import com.banco.domain.enums.TipoMovimiento;
import com.banco.dto.MovimientoResponse;
import com.banco.exception.SaldoNoDisponibleException;
import com.banco.service.MovimientoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pruebas unitarias del endpoint /movimientos (F2 y F3). */
@WebMvcTest(MovimientoController.class)
class MovimientoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovimientoService movimientoService;

    @Test
    void registrarMovimientoDevuelve201ConSaldoActualizado() throws Exception {
        when(movimientoService.registrar(any())).thenReturn(new MovimientoResponse(1L, LocalDateTime.now(),
                "478758", TipoMovimiento.RETIRO, "Retiro de 575", new BigDecimal("-575"), new BigDecimal("1425")));

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroCuenta\":\"478758\",\"valor\":-575}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoMovimiento").value("RETIRO"))
                .andExpect(jsonPath("$.saldo").value(1425));
    }

    @Test
    void registrarMovimientoSinSaldoDevuelve400ConMensaje() throws Exception {
        when(movimientoService.registrar(any())).thenThrow(new SaldoNoDisponibleException());

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroCuenta\":\"495878\",\"valor\":-1000}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Saldo no disponible"))
                .andExpect(jsonPath("$.path").value("/movimientos"));
    }
}
