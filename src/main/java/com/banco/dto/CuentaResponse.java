package com.banco.dto;

import com.banco.domain.enums.TipoCuenta;

import java.math.BigDecimal;

/**
 * Representacion publica de una cuenta, con el saldo inicial y el saldo disponible.
 */
public record CuentaResponse(
        Long id,
        String numeroCuenta,
        TipoCuenta tipoCuenta,
        BigDecimal saldoInicial,
        BigDecimal saldoDisponible,
        Boolean estado,
        String clienteId,
        String cliente) {
}
