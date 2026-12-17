package com.banco.dto;

import com.banco.domain.enums.TipoCuenta;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Una fila del estado de cuenta, equivalente al "Ejemplo Json" del enunciado. */
public record ReporteMovimiento(
        @JsonFormat(pattern = "d/M/yyyy") LocalDate fecha,
        String cliente,
        String numeroCuenta,
        TipoCuenta tipo,
        BigDecimal saldoInicial,
        Boolean estado,
        BigDecimal movimiento,
        BigDecimal saldoDisponible) {
}
