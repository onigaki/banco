package com.banco.dto;

import com.banco.domain.enums.TipoCuenta;

import java.math.BigDecimal;

/**
 * Resumen de una cuenta dentro del estado de cuenta: saldos y totales del periodo.
 */
public record ReporteCuenta(
        String numeroCuenta,
        TipoCuenta tipo,
        BigDecimal saldoInicial,
        BigDecimal saldoDisponible,
        Boolean estado,
        BigDecimal totalCreditos,
        BigDecimal totalDebitos) {
}
